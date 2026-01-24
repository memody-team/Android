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

    suspend fun createBitmapFromView(context: Context, imageUrl: String?): Bitmap = withContext(Dispatchers.IO) {
        // dp를 픽셀로 변환하는 함수 (이미지 둥글기 설정용)
        fun dpToPx(dp: Int): Int = (dp * context.resources.displayMetrics.density).toInt()

        // 1. 이미지 다운로드 (IO 스레드)
        val imageBitmap: Bitmap? = try {
            Glide.with(context)
                .asBitmap()
                .load(imageUrl)
                // ★ 핵심: 이미지를 꽉 차게(CenterCrop) 하고, 모서리를 16dp만큼 둥글게 깎음
                .transform(CenterCrop(), RoundedCorners(dpToPx(16)))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .submit(150, 150)
                .get()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

        // 2. 뷰 생성 및 그리기 (Main 스레드)
        withContext(Dispatchers.Main) {
            val inflater = LayoutInflater.from(context)
            val view = inflater.inflate(R.layout.item_custom_marker, null)

            val imageView = view.findViewById<ImageView>(R.id.ivAlbumCover)

            // 이미지 설정
            if (imageBitmap != null) {
                imageView.setImageBitmap(imageBitmap)
            } else {
                imageView.setImageDrawable(
                    ContextCompat.getDrawable(context, R.color.gray_light)
                )
            }

            // 3. 뷰 크기 측정 (Measure)
            val spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            view.measure(spec, spec)

            // 위치 잡기 (Layout)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            // 4. 비트맵 생성 (Canvas에 그리기)
            val finalBitmap = Bitmap.createBitmap(
                view.measuredWidth,
                view.measuredHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(finalBitmap)
            view.draw(canvas)

            finalBitmap // 리턴
        }
    }
}