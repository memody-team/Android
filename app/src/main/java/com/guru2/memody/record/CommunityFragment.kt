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

    // 커뮤니티 프레그먼트가 들어갈 바인딩 변수 선언
    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCommunityBinding.bind(view)

        // 뒤로가기 버튼 클릭 리스너, 현재 프레그먼트 스택에서 제거, 지도로 복귀
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 리사이클러 뷰 설정
        binding.rvCommunity.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCommunity.setHasFixedSize(true) // 리사이클러뷰 성능 최적화

        // 커뮤니티 초기 화면 생성
        fetchCommunityData()
    }

    // 커뮤니티 데이터 로드 메서드
    private fun fetchCommunityData() {
        // 프래그먼트의 수명주기에 맞춰 비동기 작업 수행 (뷰가 파괴되면 자동 취소됨)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getCommunity()

                if (response.isSuccessful && response.body() != null) {
                    val communityList: List<CommunityDto> = response.body()!!

                    // 어뎁터를 통해 커뮤니티 데이터 리스트 화면에 표시
                    if (communityList.isNotEmpty()) {
                        val adapter = CommunityAdapter(communityList)
                        binding.rvCommunity.adapter = adapter
                    } else {
                        // 게시물이 0개일 경우 알림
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

    // 화면 종료
    // _binding을 null로 만들어 메모리 누수 방지
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}