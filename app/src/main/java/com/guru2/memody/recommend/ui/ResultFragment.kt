package com.guru2.memody.recommend.ui

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.adapter.RecommendResultAdapter
import com.guru2.memody.model.RecommendRequest
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class ResultFragment : Fragment(R.layout.fragment_recommend_result) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val btnHome = view.findViewById<TextView>(R.id.btnHome)
        val rv = view.findViewById<RecyclerView>(R.id.rvTracks)

        rv.layoutManager = LinearLayoutManager(requireContext())

        ivBack.setOnClickListener {
            requireActivity().setResult(Activity.RESULT_CANCELED)
            requireActivity().finish()
        }

        btnHome.setOnClickListener {
            requireActivity().setResult(Activity.RESULT_OK)
            requireActivity().finish()
        }

        requestRecommend(rv)
    }

    private fun requestRecommend(rv: RecyclerView) {
        val moment = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()
        val mood = arguments?.getString(RecommendArgs.KEY_MOOD).orEmpty()
        val artists = arguments?.getStringArrayList(RecommendArgs.KEY_ARTISTS) ?: arrayListOf()
        val genres = arguments?.getStringArrayList(RecommendArgs.KEY_GENRES) ?: arrayListOf()

        val request = RecommendRequest(
            moment = moment,
            mood = mood,
            artistNames = artists,
            genreNames = genres
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitClient.instance.recommendMusic(request)
                Log.e("RECOMMEND", "code=${resp.code()} ok=${resp.isSuccessful}")

                if (!resp.isSuccessful) {
                    Log.e("RECOMMEND", "errorBody=${resp.errorBody()?.string()}")
                    rv.adapter = RecommendResultAdapter(emptyList()) { }
                    return@launch
                }

                val body = resp.body().orEmpty()

                val items = body.map { dto ->
                    ResultTrackItem(
                        id = dto.musicId.toString(),
                        title = dto.name,
                        artist = dto.artist,
                        thumbnailUrl = dto.thumbnailUrl
                    )
                }

                rv.adapter = RecommendResultAdapter(items) { _ ->
                }

            } catch (e: Exception) {
                Log.e("RECOMMEND", "exception", e)
                rv.adapter = RecommendResultAdapter(emptyList()) { }
            }
        }
    }
}
