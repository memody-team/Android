package com.example.memody.recommend.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.memody.R
import com.example.memody.databinding.FragmentOnboardingChoiceBinding
import com.google.android.material.chip.Chip

class MomentFragment : Fragment() {

    private var _binding: FragmentOnboardingChoiceBinding? = null
    private val binding get() = _binding!!

    private val titleText = "지금 어떤 순간에 음악이 필요하신가요?"
    private val options = listOf(
        "출근중", "퇴근중", "산책중", "운동중",
        "공부중", "쉬는 시간", "집중하고 싶을 때",
        "잠들기 전"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingChoiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 질문 세팅
        binding.tvTitle.text = titleText
        binding.tvSub.text = "지금 어떤 순간에 음악이 필요하신가요?\n필요한 순간을 선택해주세요."

        // ✅ ChipGroup 초기화
        binding.chipGroup.removeAllViews()

        // ✅ Moment는 1개 선택
        binding.chipGroup.isSingleSelection = true
        binding.chipGroup.isSelectionRequired = true

        // ✅ selector 컬러 가져오기
        val chipBackground = ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
        val chipTextColor = ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)

        // ✅ 테두리는 고정 회색
        val chipStrokeColor = ColorStateList.valueOf(
            ContextCompat.getColor(requireContext(), R.color.chip_stroke)
        )

        options.forEach { text ->
            val chip = Chip(requireContext()).apply {
                this.text = text

                isCheckable = true
                isCheckedIconVisible = false

                // 크기/패딩
                minHeight = resources.getDimensionPixelSize(R.dimen.chip_height_44)
                chipStartPadding = resources.getDimension(R.dimen.chip_padding_18)
                chipEndPadding = resources.getDimension(R.dimen.chip_padding_18)
                textSize = 14f

                // 선택/비선택 색상 적용
                chipBackgroundColor = chipBackground
                setTextColor(chipTextColor)

                // 테두리
                chipStrokeWidth = 1f
                this.chipStrokeColor = chipStrokeColor

                isClickable = true
                isFocusable = true
            }

            binding.chipGroup.addView(chip)
        }

        // ✅ 다음 버튼 비활성화 시작
        setNextButtonEnabled(false)

        // ✅ 칩 선택되면 버튼 활성화
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            setNextButtonEnabled(checkedIds.isNotEmpty())
        }

        // ✅ 다음 버튼 클릭 → 다음 화면 이동
        binding.btnNext.setOnClickListener {
            findNavController().navigate(R.id.action_momentFragment_to_moodFragment)
        }
    }

    private fun setNextButtonEnabled(enabled: Boolean) {
        binding.btnNext.isEnabled = enabled
        binding.btnNext.alpha = if (enabled) 1f else 0.5f
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
