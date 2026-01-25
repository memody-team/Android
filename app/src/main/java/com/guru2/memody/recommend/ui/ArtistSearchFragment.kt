package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R

class ArtistSearchFragment : Fragment(R.layout.fragment_artist_search) {

    private val allArtists = listOf(
        "아이유", "AKMU", "태연", "NMIXX", "뉴진스",
        "데이식스", "10CM", "로제", "헤이즈", "백예린"
    )               //추후 수정

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val etQuery = view.findViewById<EditText>(R.id.etQuery)
        val ivClear = view.findViewById<ImageView>(R.id.ivClear)
        val rv = view.findViewById<RecyclerView>(R.id.rvArtists)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        rv.layoutManager = LinearLayoutManager(requireContext())

        fun showList(list: List<String>) {
            rv.adapter = ArtistSearchAdapter(list.take(9)) { selectedName ->
                val nav = findNavController()
                nav.previousBackStackEntry?.savedStateHandle?.set(
                    ArtistFragment.KEY_SELECTED_ARTIST_NAME,
                    selectedName
                )
                nav.popBackStack()
            }
            rv.visibility = View.VISIBLE
        }

        // 검색창 클릭 → 리스트 표시
        etQuery.setOnClickListener {
            showList(allArtists)
        }
        etQuery.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) showList(allArtists)
        }

        // 검색어 입력 시 필터링
        etQuery.addTextChangedListener { editable ->
            val query = editable?.toString().orEmpty().trim()
            val filtered = if (query.isEmpty()) {
                allArtists
            } else {
                allArtists.filter { it.contains(query, ignoreCase = true) }
            }
            showList(filtered)
        }

        // X 버튼: 검색어만 초기화
        ivClear.setOnClickListener {
            etQuery.text?.clear()
        }
    }
}
