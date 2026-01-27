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
            // 결과 화면에서 뒤로가기 = 추천 플로우 취소로 처리
            requireActivity().setResult(Activity.RESULT_CANCELED)
            requireActivity().finish()
        }

        btnHome.setOnClickListener {
            // 홈으로 = 추천 완료로 처리 (호출한 쪽에서 분기 가능)
            requireActivity().setResult(Activity.RESULT_OK)
            requireActivity().finish()
        }

        // 결과 화면은 진입 시점에 바로 추천 요청을 수행
        requestRecommend(rv)
    }

    private fun requestRecommend(rv: RecyclerView) {
        // 요청 데이터는 이전 화면에서 전달된 값만 사용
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
                    // 실패 시 화면은 빈 상태로 유지 (다음 동작은 상위 플로우에서 결정)
                    Log.e("RECOMMEND", "errorBody=${resp.errorBody()?.string()}")
                    rv.adapter = RecommendResultAdapter(emptyList()) { }
                    return@launch
                }

                val body = resp.body().orEmpty()

                // 화면 표시용 모델로만 변환 (dto 구조를 UI에 직접 끌고 오지 않음)
                val items = body.map { dto ->
                    ResultTrackItem(
                        id = dto.musicId.toString(),
                        title = dto.name,
                        artist = dto.artist,
                        thumbnailUrl = dto.thumbnailUrl
                    )
                }

                // 아이템 클릭은 현재 화면에서 별도 동작 없음
                rv.adapter = RecommendResultAdapter(items) { _ ->
                }

            } catch (e: Exception) {
                // 예외도 동일하게 빈 상태 처리
                Log.e("RECOMMEND", "exception", e)
                rv.adapter = RecommendResultAdapter(emptyList()) { }
            }
        }
    }
}
