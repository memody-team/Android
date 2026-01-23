package com.example.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.memody.model.MusicInfo
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PinSearchBottomSheetFragment : BottomSheetDialogFragment() {

    // ✅ MapFragment에서 searchSheet.onPickMusic = { } 하려면 필수
    var onPickMusic: ((MusicInfo) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // UI는 나중에 만들고, 지금은 빌드부터 통과시키기
        return View(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 지금은 테스트용 더미 음악 선택해서 바로 다음 화면으로 넘어가게 함
        val dummy = MusicInfo(
            musicId = "dummy_001",
            title = "Test Song",
            artist = "Test Artist",
            albumImageUrl = null
        )

        onPickMusic?.invoke(dummy)
        dismiss()
    }
}