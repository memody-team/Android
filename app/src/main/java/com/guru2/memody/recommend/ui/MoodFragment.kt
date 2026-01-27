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

class MoodFragment : Fragment(R.layout.fragment_home_mood) {

    // UI 표시용 텍스트 목록
    private val moods = listOf(
        "편안해요", "설레요", "신나요", "기분이 좋아요", "에너지가 필요해요",
        "멍해요", "생각이 많아요", "지쳐요", "혼자 있고 싶어요", "우울해요", "복잡해요"
    )

    // 서버 전달값은 enum 기준으로 고정 관리
    private val moodMap = mapOf(
        "편안해요" to "OKAY",
        "설레요" to "EXCITED",
        "신나요" to "ENERGETIC",
        "기분이 좋아요" to "FEELING_GOOD",
        "에너지가 필요해요" to "NEED_ENERGY",
        "멍해요" to "DAZED",
        "생각이 많아요" to "OVERTHINKING",
        "지쳐요" to "TIRED",
        "혼자 있고 싶어요" to "WANT_TO_BE_ALONE",
        "우울해요" to "DEPRESSED",
        "복잡해요" to "OVERWHELMED"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 이전 단계(moment)는 그대로 이어서 전달
        val momentEnum = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupMood)

        // 선택 전에는 진행 불가
        setNextEnabled(btnNext, false)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        // 단일 선택만 허용, 재클릭 시 해제 가능
        chipGroup.isSingleSelection = true
        chipGroup.isSelectionRequired = false
        chipGroup.clearCheck()
        chipGroup.removeAllViews()

        // 칩 색상 규칙은 selector 리소스로 통일
        val chipBg = ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
        val chipText = ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)

        moods.forEach { text ->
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

        // 선택 여부만 보고 CTA 상태를 토글
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            setNextEnabled(btnNext, checkedIds.isNotEmpty())
        }

        btnNext.setOnClickListener {
            val checkedId = chipGroup.checkedChipId
            if (checkedId == View.NO_ID) return@setOnClickListener

            // 서버로는 enum만 전달
            val selectedText = chipGroup.findViewById<Chip>(checkedId).text?.toString().orEmpty()
            val moodEnum = moodMap[selectedText].orEmpty()
            if (moodEnum.isBlank()) return@setOnClickListener

            val args = Bundle().apply {
                putString(RecommendArgs.KEY_MOMENT, momentEnum)
                putString(RecommendArgs.KEY_MOOD, moodEnum)
            }
            findNavController().navigate(R.id.action_moodFragment_to_artistFragment, args)
        }
    }

    private fun setNextEnabled(btn: TextView, enabled: Boolean) {
        // CTA 상태는 한 함수로만 관리
        btn.isEnabled = enabled
        btn.isClickable = enabled
        btn.isFocusable = enabled
        btn.setBackgroundResource(if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled)
        btn.setTextColor(requireContext().getColor(if (enabled) R.color.white else R.color.gray_30))
    }
}
