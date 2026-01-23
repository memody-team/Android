package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentOnboardingArtistBinding

class ArtistFragment : Fragment() {

    private var _binding: FragmentOnboardingArtistBinding? = null
    private val binding get() = _binding!!

    private val artistList = listOf(
        "아이유", "뉴진스", "태연", "지코", "백예린", "Crush", "10CM",
        "BTS", "세븐틴", "데이식스", "에스파", "르세라핌"
    )

    private val selectedSet = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingArtistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        // 뒤로가기
//        binding.btnBack.setOnClickListener {
//            findNavController().popBackStack()
//        }
//
//        // RecyclerView 연결
//        binding.rvArtists.layoutManager = LinearLayoutManager(requireContext())
//        binding.rvArtists.adapter = ArtistAdapter(
//            items = artistList,
//            selectedSet = selectedSet,
//            onSelectionChanged = { setNextButtonEnabled(it.isNotEmpty()) }
//        )

        // 다음 버튼 초기 비활성화
        setNextButtonEnabled(false)

        // 다음 화면 이동
        binding.btnNext.setOnClickListener {
            findNavController().navigate(R.id.action_artistFragment_to_genreFragment)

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
