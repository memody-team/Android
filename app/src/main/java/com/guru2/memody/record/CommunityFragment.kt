package com.guru2.memody.record

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.R
import com.guru2.memody.adapter.CommunityAdapter
import com.guru2.memody.databinding.FragmentCommunityBinding
import com.guru2.memody.model.CommunityDto
import com.guru2.memody.model.CommunityResponseDto
import com.guru2.memody.model.RecordDetailDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class CommunityFragment : Fragment(R.layout.fragment_community) {

    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCommunityBinding.bind(view)

        // 뒤로가기 버튼
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 리사이클러뷰 기본 설정 (성능 최적화)
        binding.rvCommunity.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCommunity.setHasFixedSize(true)

        // 데이터 불러오기
        fetchCommunityData()
    }

    private fun fetchCommunityData() {
        lifecycleScope.launch {
            try {
                // 1. 서버 요청 (GroupingDto 리스트를 받음)
                val response = RetrofitClient.instance.getCommunity()

                if (response.isSuccessful && response.body() != null) {
                    val communityList: List<CommunityDto> = response.body()!!

                    if (communityList.isNotEmpty()) {
                        // 2. 어댑터 연결
                        val adapter = CommunityAdapter(communityList)
                        binding.rvCommunity.adapter = adapter
                    } else {
                        Toast.makeText(requireContext(), "아직 게시물이 없습니다.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("Community", "Response Failed: ${response.code()}")
                    Toast.makeText(requireContext(), "데이터를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e("Community", "Network Error", e)
                Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}