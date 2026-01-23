package com.guru2.memody.ui

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import com.guru2.memody.R
import com.guru2.memody.data.DatabaseProvider
import com.guru2.memody.data.PinEntity
import com.guru2.memody.databinding.BottomsheetPinWriteBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.guru2.memody.record.MusicSearchActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PinWriteBottomSheetFragment : BottomSheetDialogFragment(R.layout.bottomsheet_pin_write) {

    private var _binding: BottomsheetPinWriteBinding? = null
    private val binding get() = _binding!!

    private var myUid: String = "user_me"
    private var myName: String = "임"
    private var lat: Double = 0.0
    private var lng: Double = 0.0

    // 음악 선택 결과
    private var selectedTitle: String? = null
    private var selectedArtist: String? = null
    private var selectedCoverResName: String? = null

    // 장소 사진
    private var selectedPlacePhotoUri: String? = null

    // ===== 갤러리 선택 런처 =====
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                selectedPlacePhotoUri = uri.toString()

                binding.imgPlacePhoto.setImageURI(uri)
                binding.imgPlacePhoto.visibility = View.VISIBLE

                binding.btnRemovePlacePhoto.visibility = View.VISIBLE
                binding.imgPlus.visibility = View.GONE
                binding.tvAddPlacePhoto.visibility = View.GONE
            }
        }

    // ===== 음악 선택 런처 (더미) =====
    private val pickMusicLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
            val data = result.data ?: return@registerForActivityResult

            selectedTitle = data.getStringExtra("title") ?: "Super Shy"
            selectedArtist = data.getStringExtra("artist") ?: "NewJeans"
            selectedCoverResName = "dummy_cover_1"

            binding.tvMusicTitle.text = selectedTitle
            binding.tvMusicArtist.text = selectedArtist

            val coverResId = resources.getIdentifier(
                selectedCoverResName,
                "drawable",
                requireContext().packageName
            )
            if (coverResId != 0) binding.imgCover.setImageResource(coverResId)
            else binding.imgCover.setImageResource(R.drawable.ic_album_placeholder)
        }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet =
                dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                BottomSheetBehavior.from(it).apply {
                    state = BottomSheetBehavior.STATE_EXPANDED
                    skipCollapsed = true
                }
            }
        }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = BottomsheetPinWriteBinding.bind(view)

        myUid = arguments?.getString(ARG_UID) ?: "user_me"
        myName = arguments?.getString(ARG_NAME) ?: "임"
        lat = arguments?.getDouble(ARG_LAT) ?: 0.0
        lng = arguments?.getDouble(ARG_LNG) ?: 0.0

        // 초기 텍스트
        binding.tvMusicTitle.text = selectedTitle ?: "선택된 음악 없음"
        binding.tvMusicArtist.text = selectedArtist ?: "아티스트"

        // 닫기/뒤로
        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnBack.setOnClickListener { dismiss() }

        // ===== 음악 선택 (더미 Activity) =====
        binding.musicCard.setOnClickListener {
            val intent = Intent(requireContext(), MusicSearchActivity::class.java)
            pickMusicLauncher.launch(intent)
        }

        // ===== 장소 사진 추가 =====
        binding.placePhotoCard.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // 사진 제거
        binding.btnRemovePlacePhoto.setOnClickListener {
            selectedPlacePhotoUri = null
            binding.imgPlacePhoto.setImageDrawable(null)
            binding.imgPlacePhoto.visibility = View.GONE

            binding.btnRemovePlacePhoto.visibility = View.GONE
            binding.imgPlus.visibility = View.VISIBLE
            binding.tvAddPlacePhoto.visibility = View.VISIBLE
        }

        // 현재 위치 기준 설정 버튼 (일단 기능 placeholder)
        binding.btnSetCurrentLocation.setOnClickListener {
            // TODO: 내 위치 받아서 lat/lng 업데이트할 예정
        }

        // 저장
        binding.btnSavePin.setOnClickListener {
            savePin()
        }
    }

    private fun savePin() {
        val title = selectedTitle ?: "Dummy Song"
        val artist = selectedArtist ?: "Dummy Artist"
        val cover = selectedCoverResName ?: "dummy_cover_1"
        val memo = binding.etMemo.text?.toString()?.trim().orEmpty()

        val pin = PinEntity(
            ownerUserId = myUid,
            ownerName = myName,
            lat = lat,
            lng = lng,
            createdAt = System.currentTimeMillis(),
            trackTitle = title,
            artistName = artist,
            albumCoverResName = cover,
            memo = memo,
            placePhotoUri = selectedPlacePhotoUri
        )

        CoroutineScope(Dispatchers.IO).launch {
            DatabaseProvider.get(requireContext()).pinDao().insert(pin)
            launch(Dispatchers.Main) { dismiss() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_UID = "arg_uid"
        private const val ARG_NAME = "arg_name"
        private const val ARG_LAT = "arg_lat"
        private const val ARG_LNG = "arg_lng"

        fun newInstance(myUid: String, myName: String, lat: Double, lng: Double): PinWriteBottomSheetFragment {
            return PinWriteBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_UID, myUid)
                    putString(ARG_NAME, myName)
                    putDouble(ARG_LAT, lat)
                    putDouble(ARG_LNG, lng)
                }
            }
        }
    }
}
