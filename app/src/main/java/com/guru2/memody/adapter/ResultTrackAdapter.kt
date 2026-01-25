package com.guru2.memody.recommend.ui.
        
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemResultTrackBinding
import com.guru2.memody.recommend.ui.ResultTrackItem
import kotlin.math.min

class ResultAdapter(
    private val items: List<ResultTrackItem>,
    private val onClick: (ResultTrackItem) -> Unit
) : RecyclerView.Adapter<RecommendResultAdapter.VH>() {

    inner class VH(val binding: ItemResultTrackBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemResultTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        // 서버에서 받은 썸네일 URL
        holder.binding.ivCover.load(item.thumbnailUrl) {
            placeholder(R.drawable.bg_tile_image_clip)
            error(R.drawable.bg_tile_image_clip)
            crossfade(true)
        }

        holder.binding.root.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount(): Int = min(items.size, 12)
}
