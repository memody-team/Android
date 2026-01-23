package com.example.memody.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.R
import com.example.memody.data.PinEntity
import com.example.memody.databinding.ItemOtherPinBinding
import com.example.memody.databinding.ItemOtherPinHeaderBinding
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class OtherPinListAdapter(
    private val onClickPin: (PinEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    sealed class Row {
        data class Header(val userName: String) : Row()
        data class Pin(val pin: PinEntity) : Row()
    }

    private val rows = mutableListOf<Row>()

    fun submitPins(pins: List<PinEntity>, myUid: String) {
        rows.clear()

        val others = pins.filter { it.ownerUserId != myUid }
        val grouped = others.groupBy { it.ownerName }

        grouped.forEach { (userName, list) ->
            rows.add(Row.Header(userName))
            list.forEach { rows.add(Row.Pin(it)) }
        }

        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (rows[position]) {
            is Row.Header -> 0
            is Row.Pin -> 1
        }
    }

    override fun getItemCount(): Int = rows.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            val b = ItemOtherPinHeaderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            HeaderVH(b)
        } else {
            val b = ItemOtherPinBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            PinVH(b)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderVH).bind(row)
            is Row.Pin -> (holder as PinVH).bind(row.pin)
        }
    }

    inner class HeaderVH(private val binding: ItemOtherPinHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Row.Header) {
            binding.tvUserName.text = item.userName
            binding.tvBadge.text = item.userName.firstOrNull()?.toString() ?: "?"
        }
    }

    inner class PinVH(private val binding: ItemOtherPinBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pin: PinEntity) {
            binding.tvTitle.text = pin.trackTitle
            binding.tvArtist.text = pin.artistName
            binding.tvOwner.text = "by ${pin.ownerName}"

            // 🔥 너가 만든 item_other_pin.xml에 tvMemo가 "제약조건 연결이 없음" 상태라
            // 화면에 안 뜰 수도 있음 (아래에서 XML도 같이 수정해줄게)
            binding.tvMemo.text = pin.memo

            binding.imgCover.setImageResource(R.drawable.dummy_cover_1)

            // 좋아요 표시
            renderLike(binding.btnLike, pin.isLikedByMe, pin.likeCount)

            // 카드 클릭 -> 상세 바텀시트
            binding.root.setOnClickListener { onClickPin(pin) }

            // 좋아요 토글 (UI만)
            binding.btnLike.setOnClickListener {
                val newLiked = !pin.isLikedByMe
                val newCount =
                    if (newLiked) pin.likeCount + 1
                    else (pin.likeCount - 1).coerceAtLeast(0)

                renderLike(binding.btnLike, newLiked, newCount)
            }
        }

        private fun renderLike(btn: MaterialButton, liked: Boolean, count: Int) {
            val formatted = NumberFormat.getNumberInstance(Locale.US).format(count)
            btn.text = formatted

            if (liked) {
                btn.backgroundTintList = ColorStateList.valueOf(0xFFFF4D7D.toInt())
                btn.setTextColor(0xFFFFFFFF.toInt())
                btn.iconTint = ColorStateList.valueOf(0xFFFFFFFF.toInt())
            } else {
                btn.backgroundTintList = ColorStateList.valueOf(0xFF3A3B46.toInt())
                btn.setTextColor(0xFFFFFFFF.toInt())
                btn.iconTint = ColorStateList.valueOf(0xFFBDBDBD.toInt())
            }
        }
    }
}
