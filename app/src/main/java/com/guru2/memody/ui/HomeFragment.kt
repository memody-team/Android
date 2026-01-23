package com.guru2.memody.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.adapter.HomeMusicAdapter
import com.guru2.memody.adapter.TodayBannerAdapter
import com.guru2.memody.databinding.FragmentHomeBinding
import com.guru2.memody.model.HomeDto
import com.guru2.memody.model.HomeMusicItem
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var todayBannerAdapter: TodayBannerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.sectionToday.visibility = View.GONE

        todayBannerAdapter = TodayBannerAdapter(
            onClickGo = {
                startActivity(Intent(requireContext(), RecommendOnboardingActivity::class.java))
            }
        )

        // rvToday (가로)
        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            isNestedScrollingEnabled = false
        }

        // 하단 3개 리스트 초기화
        setupHorizontal(binding.rvRecent, emptyList()) { }
        setupHorizontal(binding.rvAlbum, emptyList()) { }
        setupHorizontal(binding.rvArtist, emptyList()) { }

        fetchHome()
    }

    private fun fetchHome() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitClient.instance.getHome()
                Log.e("HOME", "code=${resp.code()} ok=${resp.isSuccessful}")

                if (!resp.isSuccessful) {
                    Log.e("HOME", "errorBody=${resp.errorBody()?.string()}")
                    return@launch
                }

                val home = resp.body() ?: return@launch
                bindHome(home)

            } catch (e: Exception) {
                Log.e("HOME", "exception", e)
            }
        }
    }

    private fun bindHome(home: HomeDto) {

        // 서버 todayRecommends (nullable 가능성 대비)
        val todayList = home.todayRecommends.orEmpty()

        // 확인 로그 (제거 가능)
        Log.e("HOME", "todayRecommends size=${todayList.size}")

        //todayList 기준으로 배너/카드
        if (todayList.isEmpty()) {
            // 배너 모드
            binding.sectionToday.visibility = View.VISIBLE
            binding.tvTodayTitle.visibility = View.GONE
            binding.rvToday.adapter = todayBannerAdapter
        } else {
            // 카드 모드
            binding.sectionToday.visibility = View.VISIBLE
            binding.tvTodayTitle.visibility = View.VISIBLE

            val todayItems = todayList.map {
                HomeMusicItem(
                    musicId = it.musicId.toLong(),
                    title = it.title,
                    artist = it.artist,
                    thumbnailUrl = it.thumbnailUrl
                )
            }

            binding.rvToday.adapter = HomeMusicAdapter(todayItems) { clicked ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, TrackDetailFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        // 최근 저장 곡
        val recentItems = home.savedMusic.orEmpty().map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl,
                region = it.region
            )
        }
        setupHorizontal(binding.rvRecent, recentItems) { clicked ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 앨범 추천
        val albumItems = home.albumRecommends.orEmpty().map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl
            )
        }
        setupHorizontal(binding.rvAlbum, albumItems) { clicked ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AlbumDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 아티스트 추천
        val artistItems = home.artistRecommends.orEmpty().map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl
            )
        }
        setupHorizontal(binding.rvArtist, artistItems) { clicked ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }

    }

    private fun setupHorizontal(
        rv: RecyclerView,
        list: List<HomeMusicItem>,
        onClickItem: (HomeMusicItem) -> Unit
    ) {
        rv.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv.adapter = HomeMusicAdapter(list, onClickItem)
        rv.isNestedScrollingEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
