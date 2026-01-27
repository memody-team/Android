package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ArtistSearchFragment : Fragment(R.layout.fragment_artist_search) {

    private lateinit var adapter: ArtistSearchAdapter
    private var searchJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val etQuery = view.findViewById<EditText>(R.id.etQuery)
        val ivClear = view.findViewById<ImageView>(R.id.ivClear)
        val rv = view.findViewById<RecyclerView>(R.id.rvArtists)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        adapter = ArtistSearchAdapter { selectedName ->
            // 선택 결과는 이전 화면(ArtistFragment)으로만 돌려줌
            val nav = findNavController()
            nav.previousBackStackEntry?.savedStateHandle?.set(
                ArtistFragment.KEY_SELECTED_ARTIST_NAME,
                selectedName
            )
            nav.popBackStack()
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        rv.visibility = View.VISIBLE

        // 입력값은 서버 호출로 바로 연결, 디바운스로 호출 빈도만 제한
        etQuery.addTextChangedListener { editable ->
            val query = editable?.toString().orEmpty().trim()

            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(250)

                // 공백/빈값이면 결과만 비움 (불필요한 요청 방지)
                if (query.isBlank()) {
                    adapter.submit(emptyList())
                    return@launch
                }

                requestSearch(query)
            }
        }

        ivClear.setOnClickListener {
            // 입력/결과 상태를 같이 초기화
            etQuery.text?.clear()
            adapter.submit(emptyList())
        }
    }

    private suspend fun requestSearch(query: String) {
        try {
            val resp = RetrofitClient.instance.searchArtist(query)
            Log.e("ARTIST_SEARCH", "code=${resp.code()} ok=${resp.isSuccessful}")

            if (!resp.isSuccessful) {
                Log.e("ARTIST_SEARCH", "errorBody=${resp.errorBody()?.string()}")
                adapter.submit(emptyList())
                return
            }

            // 이름 기준 중복 제거 + 최대 9개만 노출
            val list = resp.body().orEmpty()
                .distinctBy { it.artistName }
                .take(9)

            adapter.submit(list)

        } catch (e: Exception) {
            // 네트워크/파싱 실패 시 화면은 빈 상태로 유지
            Log.e("ARTIST_SEARCH", "exception", e)
            adapter.submit(emptyList())
        }
    }
}
