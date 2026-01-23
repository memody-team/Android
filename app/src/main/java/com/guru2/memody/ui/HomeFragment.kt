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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 오늘의 추천곡(배너)
        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            adapter = TodayBannerAdapter(
                onClickGo = {
                    startActivity(Intent(requireContext(), RecommendOnboardingActivity::class.java))
                }
            )
            isNestedScrollingEnabled = false
        }

        // 아래 3개 섹션은 일단 빈 리스트로 시작 (API 성공 후 채움)
        setupHorizontal(binding.rvRecent, emptyList()) { /* click */ }
        setupHorizontal(binding.rvAlbum, emptyList()) { /* click */ }
        setupHorizontal(binding.rvArtist, emptyList()) { /* click */ }

        binding.imgRecentChevron.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RecentListFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.imgArtistChevron.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ArtistDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.sectionArtist.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ArtistDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 홈 API 호출
        fetchHome()
    }

    private fun fetchHome() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitClient.instance.getHome()
                Log.e("HOME", "code=${resp.code()} ok=${resp.isSuccessful}")
                Log.e("HOME", "err=${resp.errorBody()?.string()}")

                if (!resp.isSuccessful) return@launch

                val home = resp.body() ?: return@launch
                bindHome(home)

            } catch (e: Exception) {
                Log.e("HOME", "exception", e)
            }
        }
    }

    private fun bindHome(home: HomeDto) {
        // 일단 로그로만 확인
        Log.e("HOME", "todayRecommends size=${home.todayRecommends.size}")
        Log.e("HOME", "artistName=${home.artistName}")

        // 최근 저장한 곡(savedMusic)
        val recentList: List<HomeMusicItem> = home.savedMusic.map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl,
                region = it.region
            )
        }

        // 앨범 추천(albumRecommends)
        val albumList: List<HomeMusicItem> = home.albumRecommends.map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl
            )
        }

        // 아티스트 추천(artistRecommends)
        val artistList: List<HomeMusicItem> = home.artistRecommends.map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl
            )
        }

        // 클릭 이동은 기존대로 유지(나중에 musicId 넘겨서 상세 API 붙이면 됨)
        setupHorizontal(binding.rvRecent, recentList) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        setupHorizontal(binding.rvAlbum, albumList) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AlbumDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        setupHorizontal(binding.rvArtist, artistList) {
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
        rv.adapter = HomeMusicAdapter(list) { clickedItem ->
            onClickItem(clickedItem)
        }
        rv.isNestedScrollingEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
