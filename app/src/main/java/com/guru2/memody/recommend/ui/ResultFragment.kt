package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.recommend.ui.TrackItem
import com.guru2.memody.R

class ResultFragment : Fragment(R.layout.fragment_recommend_result) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val btnHome = view.findViewById<TextView>(R.id.btnHome)
        val rv = view.findViewById<RecyclerView>(R.id.rvTracks)

        val mock = listOf(
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10), // 여기가 문제였습니다
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10),
            TrackItem("with the IE (way up)", "제니", R.drawable.image10)
        )

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = ResultAdapter(mock) {
            // 클릭 이벤트 처리 로직
        }

        ivBack.setOnClickListener { goHome() }
        btnHome.setOnClickListener { goHome() }
    }

    private fun goHome() {
        requireActivity().finish()
    }
}