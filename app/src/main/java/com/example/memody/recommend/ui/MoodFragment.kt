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
import com.example.memody.databinding.FragmentOnboardingMoodBinding
import com.google.android.material.chip.Chip

class MoodFragment : Fragment() {

    private var _binding: FragmentOnboardingMoodBinding? = null
    private val binding get() = _binding!!

    private val options = listOf(
        "신나는", "차분한", "감성적인",
        "힐링", "집중", "몽환적인", "우울한",
        "로맨틱","생각이 많아요", "지쳐요" ,
        "기분이 좋아요","멍해요"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ ChipGroup 초기화
        binding.chipGroup.removeAllViews()
        binding.chipGroup.isSingleSelection = false
        binding.chipGroup.isSelectionRequired = false

        // ✅ selector 컬러 가져오기
        val chipBackground =
            ContextCompat.getColorStateList(requireContext(), R.color.chip_bg_selector)
        val chipTextColor =
            ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)

        options.forEach { text ->
            val chip = Chip(requireContext()).apply {
                this.text = text
                isCheckable = true
                isCheckedIconVisible = false

                // 크기 키우기
                minHeight = resources.getDimensionPixelSize(R.dimen.chip_height_44)
                chipStartPadding = resources.getDimension(R.dimen.chip_padding_18)
                chipEndPadding = resources.getDimension(R.dimen.chip_padding_18)
                textSize = 14f

                chipBackgroundColor = chipBackground
                setTextColor(chipTextColor)

                chipStrokeWidth = 1f
                chipStrokeColor = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.chip_stroke)
                )
            }

            binding.chipGroup.addView(chip)
        }

        // ✅ 다음 버튼 비활성화 시작 (중요!!)
        binding.btnNext.isEnabled = false
        binding.btnNext.alpha = 0.5f

        // ✅ 선택되면 버튼 활성화
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val selected = checkedIds.isNotEmpty()
            binding.btnNext.isEnabled = selected
            binding.btnNext.alpha = if (selected) 1f else 0.5f
        }

        // ✅ 뒤로가기
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // ✅ 다음 화면 이동
        binding.btnNext.setOnClickListener {
            findNavController().navigate(R.id.action_moodFragment_to_artistFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
