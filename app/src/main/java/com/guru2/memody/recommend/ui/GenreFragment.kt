package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.guru2.memody.adapter.GridSpacingItemDecoration
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentOnboardingGenreBinding

class GenreFragment : Fragment() {

    private var _binding: FragmentOnboardingGenreBinding? = null
    private val binding get() = _binding!!

    private val genreList = listOf(
        "발라드", "댄스", "힙합",
        "R&B/소울", "인디", "POP",
        "록/메탈","일렉트로닉/EDM",
        "재즈","클래식"
    )

    private val selectedSet = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingGenreBinding.inflate(inflater, container, false)
        return binding.root
    }

//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        // 뒤로가기
//        binding.btnBack.setOnClickListener {
//            findNavController().popBackStack()
//        }
//
//        // Grid(3열)
//        binding.rvGenre.layoutManager = GridLayoutManager(requireContext(), 3)
//
//        // spacing 12dp
//        val spacing = (resources.displayMetrics.density * 12).toInt()
//
//        // 중복 add 방지 (화면 재진입시 데코 여러번 붙는 경우 방지)
//        if (binding.rvGenre.itemDecorationCount == 0) {
//            binding.rvGenre.addItemDecoration(
//                GridSpacingItemDecoration(spanCount = 3, spacing = spacing)
//            )
//        }
//
//        // Adapter
//        binding.rvGenre.adapter = GenreAdapter(
//            items = genreList,
//            selectedSet = selectedSet,
//            onSelectionChanged = { setNextButtonEnabled(it.isNotEmpty()) }
//        )
//
//        // 다음 버튼 초기 비활성화
//        setNextButtonEnabled(false)
//
//        // 다음 이동
//        binding.btnNext.setOnClickListener {
//            findNavController().navigate(R.id.action_genreFragment_to_resultFragment)
//        }
//    }
//
//    private fun setNextButtonEnabled(enabled: Boolean) {
//        binding.btnNext.isEnabled = enabled
//        binding.btnNext.alpha = if (enabled) 1f else 0.5f
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
}
