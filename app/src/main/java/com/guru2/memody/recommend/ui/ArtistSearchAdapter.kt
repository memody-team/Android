package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemArtistRowBinding
import com.guru2.memody.model.ArtistResponseDto

class ArtistSearchAdapter(
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<ArtistSearchAdapter.VH>() {

    private val items = mutableListOf<ArtistResponseDto>()

    fun submit(list: List<ArtistResponseDto>) {
        // 검색 결과는 전체 교체 기준으로만 갱신
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemArtistRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemArtistRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val dto = items[position]

        // 서버 표시 필드: artistName
        holder.binding.tvName.text = dto.artistName

        // 서버 표시 필드: imageUrl (없거나 실패해도 타일 레이아웃은 유지)
        holder.binding.ivArtist.load(dto.imageUrl) {
            placeholder(R.drawable.bg_tile_image_clip)
            error(R.drawable.bg_tile_image_clip)
            crossfade(true)
        }

        // 선택 결과는 이름만 전달 (다음 단계/저장 규칙이 String 기준)
        holder.binding.itemRoot.setOnClickListener {
            onClick(dto.artistName)
        }
    }

    override fun getItemCount(): Int = items.size
}
