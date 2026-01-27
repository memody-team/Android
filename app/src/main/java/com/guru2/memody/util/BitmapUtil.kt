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
    /**
     * 커스텀 마커를 위한 비트맵 생성 함수
     * @param isSelected : 마커가 선택되었는지 여부 (true면 마커가 커짐)
     */
    suspend fun createBitmapFromView(context: Context, imageUrl: String?, isSelected: Boolean = false): Bitmap = withContext(Dispatchers.IO) {

        // 마커가 선택되면 크기를 키움 (기본 64dp -> 선택 시 80dp)
        val sizeDp = if (isSelected) 80 else 64
        val imageLoadSize = if (isSelected) 200 else 150 // 이미지 해상도도 높임

        // dp 단위를 픽셀로 변환하는 내부 함수
        fun dpToPx(dp: Int): Int = (dp * context.resources.displayMetrics.density).toInt()
        val sizePx = dpToPx(sizeDp)

        // 이미지 다운로드: Glide를 사용해 URL에서 이미지를 받아옴
        val imageBitmap: Bitmap? = try {
            Glide.with(context)
                .asBitmap()
                .load(imageUrl)
                .transform(CenterCrop(), RoundedCorners(dpToPx(if(isSelected) 24 else 20))) // 둥글기도 조정
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .submit(imageLoadSize, imageLoadSize)
                .get() // 다운로드가 완료될 때까지 대기 (Blocking 작업이므로 IO 스레드에서 진행)
        } catch (e: Exception) {
            e.printStackTrace()
            null // 실패 시 null 반환
        }

        // 뷰 그리기 (메인 스레드)
        withContext(Dispatchers.Main) {
            val inflater = LayoutInflater.from(context)
            val view = inflater.inflate(R.layout.item_custom_marker, null)
            val cardView = view.findViewById<androidx.cardview.widget.CardView>(R.id.cardView) // ID 확인 필요
            val imageView = view.findViewById<ImageView>(R.id.ivAlbumCover)

            // 카드뷰 크기를 sizePx로 변경
            val layoutParams = cardView.layoutParams
            layoutParams.width = sizePx
            layoutParams.height = sizePx
            cardView.layoutParams = layoutParams
            cardView.radius = dpToPx(if(isSelected) 24 else 20).toFloat() // 모서리 둥글기

            // 다운로드한 이미지가 있으면 삽입, 없으면 기본 이미지(회색 배경) 설정
            if (imageBitmap != null) {
                imageView.setImageBitmap(imageBitmap)
            } else {
                imageView.setImageDrawable(ContextCompat.getDrawable(context, R.color.gray_light))
            }

            // 뷰 크기 측정
            val spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            view.measure(spec, spec)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            // 뷰 크기만큼 비트맵을 만들고 뷰를 붙임
            val finalBitmap = Bitmap.createBitmap(
                view.measuredWidth,
                view.measuredHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(finalBitmap)
            view.draw(canvas)

            // 완성된 마커 이미지 반환
            finalBitmap
        }
    }
}