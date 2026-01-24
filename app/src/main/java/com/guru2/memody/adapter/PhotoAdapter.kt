package com.guru2.memody.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R

class PhotoAdapter(
    private val albumArtUrl: String?, // 앨범 커버 URL
    private val onAddClick: () -> Unit, // 추가 버튼 클릭 시 실행할 함수
    private val onRemoveClick: (Int) -> Unit // 삭제 버튼 클릭 시
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // 유저가 선택한 사진 리스트
    private val userPhotos = mutableListOf<Uri>()

    // 뷰 타입 상수 정의
    companion object {
        private const val TYPE_ALBUM = 0
        private const val TYPE_USER_PHOTO = 1
        private const val TYPE_ADD_BUTTON = 2
    }

    // 사진 추가
    fun addPhoto(uri: Uri) {
        if (userPhotos.size < 5) {
            userPhotos.add(uri)
            notifyDataSetChanged() // 리스트 갱신
        }
    }

    // 현재 추가된 사진 리스트 반환
    fun getPhotoList(): List<Uri> = userPhotos

    // 삭제 기능
    fun removePhoto(position: Int) {
        // position 0은 앨범커버니까, 실제 리스트 인덱스는 position - 1
        val index = position - 1
        if (index in userPhotos.indices) {
            userPhotos.removeAt(index)
            notifyDataSetChanged()
        }
    }

    // ★ 어떤 뷰 타입을 보여줄지 결정하는 로직
    override fun getItemViewType(position: Int): Int {
        return when {
            position == 0 -> TYPE_ALBUM // 첫 번째는 무조건 앨범 커버
            // 사진 개수가 5개 미만이고, 마지막 위치라면 -> 추가 버튼
            userPhotos.size < 5 && position == itemCount - 1 -> TYPE_ADD_BUTTON
            else -> TYPE_USER_PHOTO // 나머지는 유저 사진
        }
    }

    // 전체 아이템 개수 계산
    override fun getItemCount(): Int {
        return 1 + userPhotos.size + (if (userPhotos.size < 5) 1 else 0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_ALBUM -> AlbumViewHolder(inflater.inflate(R.layout.item_photo_album, parent, false))
            TYPE_ADD_BUTTON -> AddButtonViewHolder(inflater.inflate(R.layout.item_photo_add, parent, false))
            else -> UserPhotoViewHolder(inflater.inflate(R.layout.item_photo_user, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is AlbumViewHolder -> {
                Glide.with(holder.itemView.context)
                    .load(albumArtUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(holder.ivAlbumArt)
            }
            is UserPhotoViewHolder -> {
                // position 0이 앨범이므로, 리스트 인덱스는 position - 1
                val uri = userPhotos[position - 1]
                Glide.with(holder.itemView.context)
                    .load(uri)
                    .centerCrop()
                    .into(holder.ivPhoto)

                holder.btnRemove.setOnClickListener { onRemoveClick(position) }
            }
            is AddButtonViewHolder -> {
                holder.itemView.setOnClickListener { onAddClick() }
            }
        }
    }

    // --- ViewHolder 클래스들 ---
    class AlbumViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivAlbumArt: ImageView = view.findViewById(R.id.iv_album_art)
    }
    class UserPhotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPhoto: ImageView = view.findViewById(R.id.iv_user_photo)
        val btnRemove: ImageView = view.findViewById(R.id.btn_remove_photo)
    }
    class AddButtonViewHolder(view: View) : RecyclerView.ViewHolder(view)
}