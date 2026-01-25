package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.R

class ArtistSearchFragment : Fragment(R.layout.fragment_artist_search) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<android.widget.ImageView>(R.id.ivBack)
        val rv = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvArtists)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        // 임시 데이터 (여기에 기존 검색 API 결과 리스트를 연결하면 됨)
        val mock = listOf("아이유", "AKMU", "태연", "NMIXX", "뉴진스", "데이식스", "10CM")

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = ArtistSearchAdapter(mock) { selectedName ->
            findNavController().previousBackStackEntry
                ?.savedStateHandle
                ?.set("selectedArtistName", selectedName)
            findNavController().popBackStack()
        }
    }
}
