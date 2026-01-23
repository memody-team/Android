package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.databinding.ItemReasonCardBinding

class ReasonAdapter(
    private val items: List<String>
) : RecyclerView.Adapter<ReasonAdapter.VH>() {

    inner class VH(val binding: ItemReasonCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemReasonCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.tvReason.text = items[position]
        holder.binding.tvDate.text = "2026.01.08"
    }

    override fun getItemCount(): Int = items.size
}