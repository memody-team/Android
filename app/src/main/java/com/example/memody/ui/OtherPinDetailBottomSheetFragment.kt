package com.example.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.example.memody.data.DatabaseProvider
import com.example.memody.databinding.BottomsheetOtherPinDetailBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class OtherPinDetailBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomsheetOtherPinDetailBinding? = null
    private val binding get() = _binding!!

    private var pinId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pinId = arguments?.getLong(ARG_PIN_ID) ?: -1L
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetOtherPinDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // 닫기 버튼
        binding.btnClose.setOnClickListener { dismiss() }

        // 데이터 로드
        viewLifecycleOwner.lifecycleScope.launch {
            val dao = DatabaseProvider.get(requireContext()).pinDao()
            val pin = dao.getPin(pinId) ?: return@launch

            binding.tvTitle.text = pin.trackTitle
            binding.tvArtist.text = pin.artistName
            binding.tvMemo.text = pin.memo
            binding.tvLikeCount.text = pin.likeCount.toString()

            // 좋아요 버튼 (UI만)
            binding.btnLike.setOnClickListener {
                // TODO: 좋아요 기능 연결
            }

            // Spotify / AppleMusic 버튼 (일단 UI만)
            binding.btnSpotify.setOnClickListener {
                // TODO: 스포티파이 링크 연결
            }

            binding.btnAppleMusic.setOnClickListener {
                // TODO: 애플뮤직 링크 연결
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PIN_ID = "pin_id"

        fun newInstance(pinId: Long): OtherPinDetailBottomSheetFragment {
            return OtherPinDetailBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_PIN_ID, pinId)
                }
            }
        }
    }
}
