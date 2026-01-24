package com.guru2.memody.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.guru2.memody.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BitmapUtil {

    // ★ isSelected 파라미터 추가 (기본값 false)
    suspend fun createBitmapFromView(context: Context, imageUrl: String?, isSelected: Boolean = false): Bitmap = withContext(Dispatchers.IO) {

        // 선택되면 크기를 키움 (기본 64dp -> 선택 시 80dp)
        val sizeDp = if (isSelected) 80 else 64
        val imageLoadSize = if (isSelected) 200 else 150 // 이미지 해상도도 높임

        fun dpToPx(dp: Int): Int = (dp * context.resources.displayMetrics.density).toInt()
        val sizePx = dpToPx(sizeDp)

        // 1. 이미지 다운로드
        val imageBitmap: Bitmap? = try {
            Glide.with(context)
                .asBitmap()
                .load(imageUrl)
                .transform(CenterCrop(), RoundedCorners(dpToPx(if(isSelected) 24 else 20))) // 둥글기도 조정
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .submit(imageLoadSize, imageLoadSize)
                .get()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

        withContext(Dispatchers.Main) {
            val inflater = LayoutInflater.from(context)
            val view = inflater.inflate(R.layout.item_custom_marker, null)
            val cardView = view.findViewById<androidx.cardview.widget.CardView>(R.id.cardView) // ID 확인 필요
            val imageView = view.findViewById<ImageView>(R.id.ivAlbumCover)

            // ★ 카드뷰 크기 동적 조절
            val layoutParams = cardView.layoutParams
            layoutParams.width = sizePx
            layoutParams.height = sizePx
            cardView.layoutParams = layoutParams
            cardView.radius = dpToPx(if(isSelected) 24 else 20).toFloat() // 모서리 둥글기

            if (imageBitmap != null) {
                imageView.setImageBitmap(imageBitmap)
            } else {
                imageView.setImageDrawable(ContextCompat.getDrawable(context, R.color.gray_light))
            }

            // 뷰 크기 측정
            val spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            view.measure(spec, spec)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            val finalBitmap = Bitmap.createBitmap(
                view.measuredWidth,
                view.measuredHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(finalBitmap)
            view.draw(canvas)

            finalBitmap
        }
    }
}