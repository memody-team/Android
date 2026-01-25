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

        holder.binding.tvName.text = dto.artistName

        // 명세: imageUrl
        holder.binding.ivArtist.load(dto.imageUrl) {
            placeholder(R.drawable.bg_tile_image_clip)
            error(R.drawable.bg_tile_image_clip)
            crossfade(true)
        }

        holder.binding.itemRoot.setOnClickListener {
            onClick(dto.artistName)
        }
    }

    override fun getItemCount(): Int = items.size
}
