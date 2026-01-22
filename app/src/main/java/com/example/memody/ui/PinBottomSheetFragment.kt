package com.example.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.example.memody.data.DatabaseProvider
import com.example.memody.databinding.BottomsheetPinWriteBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class PinBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomsheetPinWriteBinding? = null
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
        _binding = BottomsheetPinWriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            val dao = DatabaseProvider.get(requireContext()).pinDao()
            val pin = dao.getPin(pinId) ?: return@launch

            binding.tvMusicTitle.text = pin.trackTitle
            binding.tvMusicArtist.text = pin.artistName
            binding.etMemo.setText(pin.memo)

            // 상세보기니까 수정 막고 싶으면 이렇게
            binding.etMemo.isEnabled = false
            binding.btnSavePin.visibility = View.GONE
        }

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnBack.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PIN_ID = "pin_id"

        fun newInstance(pinId: Long): PinBottomSheetFragment {
            return PinBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_PIN_ID, pinId)
                }
            }
        }
    }
}
