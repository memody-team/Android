package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.R
import com.example.memody.data.PinEntity
import com.example.memody.databinding.ItemOtherPinBinding

class OtherPinAdapter(
    private val onClick: (PinEntity) -> Unit
) : RecyclerView.Adapter<OtherPinAdapter.VH>() {

    private val items = mutableListOf<PinEntity>()

    fun submitList(list: List<PinEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(private val binding: ItemOtherPinBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pin: PinEntity) {
            binding.tvTitle.text = pin.trackTitle
            binding.tvArtist.text = pin.artistName

            // 🔥 tvMemo가 없다면 이것도 터질 수 있음 (xml에 있어야 함)
            binding.tvMemo.text = pin.memo

            // 앨범 커버
            val resId = binding.root.context.resources.getIdentifier(
                pin.albumCoverResName,
                "drawable",
                binding.root.context.packageName
            )
            binding.imgCover.setImageResource(
                if (resId != 0) resId else R.drawable.dummy_cover_1
            )

            binding.root.setOnClickListener { onClick(pin) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemOtherPinBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }
}
