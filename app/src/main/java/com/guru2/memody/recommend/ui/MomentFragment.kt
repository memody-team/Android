package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.guru2.memody.R

class OnboardingChoiceFragment : Fragment(R.layout.fragment_onboarding_choice) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        fun setNextEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.isClickable = enabled
            btnNext.isFocusable = enabled
            btnNext.setBackgroundResource(
                if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled
            )
            btnNext.setTextColor(
                requireContext().getColor(if (enabled) R.color.white else R.color.gray_30)
            )
        }

        // 초기 비활성
        setNextEnabled(false)

        // 뒤로
        ivBack.setOnClickListener { findNavController().popBackStack() }

        if (chipGroup.childCount == 0) {
            val moments = listOf(
                "출근 중", "퇴근 중", "산책 중", "운동 중",
                "공부 중", "쉬는 시간", "집중하고 싶을 때", "잠들기 전"
            )

            moments.forEach { text ->
                val chip = layoutInflater.inflate(
                    R.layout.item_choice_chip,
                    chipGroup,
                    false
                ) as Chip
                chip.text = text
                chipGroup.addView(chip)
            }
        }

        // 활성화 조건: 칩 1개 선택되면 true
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            setNextEnabled(checkedIds.isNotEmpty())
        }

        // 다음
        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            val checkedId = chipGroup.checkedChipId
            if (checkedId == View.NO_ID) {
                setNextEnabled(false)
                return@setOnClickListener
            }

            val selected = view.findViewById<Chip>(checkedId).text.toString()

            // TODO: 선택 값 저장 (ViewModel/Request에 넣기)
            // vm.choice.value = selected

            findNavController().navigate(R.id.action_momentFragment_to_moodFragment
            )
        }
    }
}
