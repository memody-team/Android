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

        // 입력할 때마다 서버 호출
        etQuery.addTextChangedListener { editable ->
            val query = editable?.toString().orEmpty().trim()

            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(250)

                if (query.isBlank()) {
                    adapter.submit(emptyList())
                    return@launch
                }

                requestSearch(query)
            }
        }

        ivClear.setOnClickListener {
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

            // 중복 제거 + 최대 9개
            val list = resp.body().orEmpty()
                .distinctBy { it.artistName }
                .take(9)

            adapter.submit(list)

        } catch (e: Exception) {
            Log.e("ARTIST_SEARCH", "exception", e)
            adapter.submit(emptyList())
        }
    }
}
