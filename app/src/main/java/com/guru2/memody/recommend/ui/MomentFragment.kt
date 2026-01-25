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

    // UI 텍스트(표시용)
    private val moments = listOf(
        "출근 중", "등교 중", "산책 중",
        "운동 중", "쉬는 시간", "잠들기 전",
        "공부 중"
    )

    // 표시 텍스트 → 서버 명세 enum
    private val momentMap = mapOf(
        "출근 중" to "COMMUTING_TO_WORK",
        "등교 중" to "COMMUTING_TO_SCHOOL",
        "산책 중" to "WALKING",
        "운동 중" to "EXERCISING",
        "쉬는 시간" to "RESTING",
        "잠들기 전" to "BEFORE_SLEEP",
        "공부 중" to "STUDYING"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)

        setNextEnabled(btnNext, false)

        ivBack.setOnClickListener { requireActivity().finish() }

        chipGroup.isSingleSelection = true
        chipGroup.isSelectionRequired = false
        chipGroup.clearCheck()
        chipGroup.removeAllViews()

        val chipBg = ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
        val chipText = ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)

        moments.forEach { text ->
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                this.text = text
                isCheckable = true
                isCheckedIconVisible = false
                chipBackgroundColor = chipBg
                setTextColor(chipText)
                chipStartPadding = resources.getDimension(R.dimen.chip_padding_16)
                chipEndPadding = resources.getDimension(R.dimen.chip_padding_16)
                minHeight = resources.getDimensionPixelSize(R.dimen.chip_height_44)
                textSize = 14f
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            setNextEnabled(btnNext, checkedIds.isNotEmpty())
        }

        btnNext.setOnClickListener {
            val checkedId = chipGroup.checkedChipId
            if (checkedId == View.NO_ID) return@setOnClickListener

            val selectedText = chipGroup.findViewById<Chip>(checkedId).text?.toString().orEmpty()
            val momentEnum = momentMap[selectedText].orEmpty()
            if (momentEnum.isBlank()) return@setOnClickListener

            val args = Bundle().apply {
                putString(RecommendArgs.KEY_MOMENT, momentEnum)
            }
            findNavController().navigate(R.id.action_momentFragment_to_moodFragment, args)
        }
    }

    private fun setNextEnabled(btn: TextView, enabled: Boolean) {
        btn.isEnabled = enabled
        btn.isClickable = enabled
        btn.isFocusable = enabled
        btn.setBackgroundResource(if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled)
        btn.setTextColor(requireContext().getColor(if (enabled) R.color.white else R.color.gray_30))
    }
}
