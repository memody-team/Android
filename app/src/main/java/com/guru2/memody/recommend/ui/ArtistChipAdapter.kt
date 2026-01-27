package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemArtistAddBinding
import com.guru2.memody.databinding.ItemArtistChipBinding

class ArtistChipAdapter(
    private val onAddClick: () -> Unit,
    private val onRemoveClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val artists = mutableListOf<String>()

    // 선택 상태에 따라 + 칩 노출 개수를 조절하기 위한 값
    // 선택 0명: 2개 / 선택 있음: 1개
    private var addCount = 2

    fun submit(list: List<String>) {
        artists.clear()
        artists.addAll(list)

        // UX 규칙: 아무도 선택되지 않았을 때는 추가 행동을 더 강조
        addCount = if (artists.isEmpty()) 2 else 1

        notifyDataSetChanged()
    }

    // 선택된 아티스트 + 추가 칩을 하나의 리스트로 표현
    override fun getItemCount(): Int = artists.size + addCount

    override fun getItemViewType(position: Int): Int {
        // 앞쪽은 선택된 아티스트, 뒤쪽은 추가 버튼
        return if (position < artists.size) VIEW_ARTIST else VIEW_ADD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_ARTIST) {
            ArtistVH(ItemArtistChipBinding.inflate(inflater, parent, false))
        } else {
            AddVH(ItemArtistAddBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ArtistVH) holder.bind(artists[position])
    }

    inner class ArtistVH(
        private val binding: ItemArtistChipBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(name: String) {
            binding.tvName.text = name

            // 제거 액션은 Adapter에서 처리하지 않고 상위로 위임
            binding.ivRemove.setOnClickListener { onRemoveClick(name) }
        }
    }

    inner class AddVH(
        binding: ItemArtistAddBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // 추가 동작 역시 Adapter에서는 이벤트만 전달
            binding.root.setOnClickListener { onAddClick() }
        }
    }

    companion object {
        private const val VIEW_ARTIST = 1
        private const val VIEW_ADD = 2
    }
}
