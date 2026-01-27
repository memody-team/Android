package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemTodayBannerBinding

class TodayBannerAdapter(
    private val onClickGo: () -> Unit
) : RecyclerView.Adapter<TodayBannerAdapter.VH>() {

    inner class VH(val binding: ItemTodayBannerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTodayBannerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        // 클릭 가능 영역을 넓혀 UX를 통일 (카드/버튼/텍스트 모두 동일 동작)
        holder.binding.cardBanner.setOnClickListener { onClickGo() }
        holder.binding.btnGoCircle.setOnClickListener { onClickGo() }
        holder.binding.tvGo.setOnClickListener { onClickGo() }
    }

    // 배너는 한 개만 노출되는 구조
    override fun getItemCount(): Int = 1
}
