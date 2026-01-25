package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemPinReviewBinding
import com.guru2.memody.model.RecordDto

class PinUserAdapter(
    private val items: List<RecordDto>
) : RecyclerView.Adapter<PinUserAdapter.PinUserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PinUserViewHolder {
        val binding = ItemPinReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PinUserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PinUserViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class PinUserViewHolder(private val binding: ItemPinReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecordDto) {
            // ★ 수정됨: item.nickname -> item.userName
            binding.tvUserName.text = "${item.userName} · ${item.regionName}"

            binding.tvComment.text = item.content

            // ★ 수정됨: item.createdAt -> item.creationDate
            binding.tvDate.text = item.creationDate

            // 프로필 아이콘 (첫 글자)
            if (item.userName.isNotEmpty()) {
                binding.ivProfile.text = item.userName.first().toString()
            } else {
                binding.ivProfile.text = "?"
            }
        }
    }
}