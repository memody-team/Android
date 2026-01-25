package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.guru2.memody.R

class MomentFragment : Fragment(R.layout.fragment_onboarding_choice) {

    private val moments = listOf(
        "출근 중", "등교 중", "산책 중",
        "운동 중", "쉬는 시간", "잠들기 전",
        "공부 중"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupMoment)

        // 다음 버튼 초기 비활성
        setNextEnabled(btnNext, false)

        ivBack.setOnClickListener {
            requireActivity().finish()
        }

        // 칩그룹 설정
        chipGroup.isSingleSelection = true
        chipGroup.isSelectionRequired = false
        chipGroup.clearCheck()
        chipGroup.removeAllViews()

        val chipBg =
            ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
        val chipText =
            ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)

        // 칩 생성
        moments.forEach { text ->
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                this.text = text
                isCheckable = true
                isCheckedIconVisible = false

                chipBackgroundColor = chipBg
                setTextColor(chipText)

                // 내부 여백 (상하 6 / 좌우 16)
                chipStartPadding = resources.getDimension(R.dimen.chip_padding_16)
                chipEndPadding = resources.getDimension(R.dimen.chip_padding_16)
                minHeight = resources.getDimensionPixelSize(R.dimen.chip_height_44)

                textSize = 14f
            }

            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                setNextEnabled(btnNext, false)
            } else {
                setNextEnabled(btnNext, true)
            }
        }

        btnNext.setOnClickListener {
            if (chipGroup.checkedChipId == View.NO_ID) return@setOnClickListener
            findNavController().navigate(R.id.action_momentFragment_to_moodFragment)
        }
    }

    private fun setNextEnabled(btn: TextView, enabled: Boolean) {
        btn.isEnabled = enabled
        btn.isClickable = enabled
        btn.isFocusable = enabled
        btn.setBackgroundResource(
            if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled
        )
        btn.setTextColor(
            requireContext().getColor(if (enabled) R.color.white else R.color.gray_30)
        )
    }
}
