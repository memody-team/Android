package com.example.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memody.R
import com.example.memody.adapter.ReasonAdapter
import com.example.memody.databinding.FragmentTrackDetailBinding

class TrackDetailFragment : Fragment() {

    private var _binding: FragmentTrackDetailBinding? = null
    private val binding get() = _binding!!

    private var isLiked = false   // ⭐ 좋아요 상태

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 뒤로가기
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // ============================
        // ⭐ 좋아요 버튼 토글
        // ============================
        updateLikeIcon()

        binding.btnLike.setOnClickListener {
            isLiked = !isLiked
            updateLikeIcon()
        }

        // 이유 리스트 (더미)
        val reasonList = listOf(
            "오늘은 잔잔하게 집중이 필요해서 이 곡을 추천했어요.",
            "너무 과하지 않고 리듬이 안정적이라 공부할 때 좋아요.",
            "가사가 감성적이라 기분 전환에도 잘 맞아요."
        )

        binding.rvReason.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReason.adapter = ReasonAdapter(reasonList)
    }

    private fun updateLikeIcon() {
        val iconRes = if (isLiked) R.drawable.ic_fill else R.drawable.ic_unfill
        binding.btnLike.setIconResource(iconRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}