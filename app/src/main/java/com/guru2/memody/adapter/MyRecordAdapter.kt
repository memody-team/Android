package com.guru2.memody.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemLibraryRecordBinding
import com.guru2.memody.model.MyRecordResponseDto

class MyRecordAdapter(
    private val items: List<MyRecordResponseDto>,
    private val onMenuClick: (String, MyRecordResponseDto) -> Unit
) : RecyclerView.Adapter<MyRecordAdapter.RecordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val binding = ItemLibraryRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class RecordViewHolder(private val binding: ItemLibraryRecordBinding) :
        RecyclerView.ViewHolder(binding.root) {

            // 데이터 바인딩
        fun bind(item: MyRecordResponseDto) {

            binding.tvTitle.text = item.title
            binding.tvArtist.text = item.artist
            binding.tvContent.text = item.content
            binding.tvDateLocation.text = "${item.recordDate} · ${item.regionName}"


            Glide.with(itemView.context)
                .load(item.thumbnail)
                .placeholder(R.drawable.img_album_art_placeholder)
                .centerCrop()
                .into(binding.ivCover)


            binding.btnMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menu.add("수정")
                popup.menu.add("삭제")
                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.title) {
                        "수정" -> onMenuClick("EDIT", item)
                        "삭제" -> onMenuClick("DELETE", item)
                    }
                    true
                }
                popup.show()
            }

            // 스포티파이 버튼 클릭 -> 링크 이동
            binding.btnSpotify.setOnClickListener {
                openUrl(item.spotifyUrl)
            }

            // 애플뮤직 버튼 클릭 -> 링크 이동
            binding.btnItunes.setOnClickListener {
                openUrl(item.itunesUrl)
            }
        }

        private fun openUrl(url: String) {
            if (url.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                itemView.context.startActivity(intent)
            } else {
                Toast.makeText(itemView.context, "링크가 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}