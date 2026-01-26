package com.guru2.memody.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.adapter.HomeMusicAdapter
import com.guru2.memody.adapter.TodayBannerAdapter
import com.guru2.memody.databinding.FragmentHomeBinding
import com.guru2.memody.detail.AlbumDetailActivity
import com.guru2.memody.detail.ArtistDetailActivity
import com.guru2.memody.detail.RecentMusicActivity
import com.guru2.memody.detail.TrackDetailActivity
import com.guru2.memody.model.HomeDto
import com.guru2.memody.model.HomeMusicItem
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.record.MusicSearchActivity
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var todayBannerAdapter: TodayBannerAdapter

    // 추천 플로우(Activity) 종료 후, 추천 완료 시에만 홈 상태를 최신화하기 위한 결과 기반 갱신
    private val recommendLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                fetchHome()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.sectionToday.visibility = View.GONE

        binding.imgSearch.setOnClickListener {
            startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
        }

        binding.imgRecentChevron.setOnClickListener {
            startActivity(Intent(requireContext(), RecentMusicActivity::class.java))
        }

        binding.imgArtistChevron.setOnClickListener {
            val intent = Intent(context, ArtistDetailActivity::class.java)
            startActivity(intent)
        }

        todayBannerAdapter = TodayBannerAdapter(
            onClickGo = {
                recommendLauncher.launch(
                    Intent(requireContext(), RecommendOnboardingActivity::class.java)
                )
            }
        )

        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            isNestedScrollingEnabled = false
        }

        // 초기 빈 리스트 세팅
        setupHorizontal(binding.rvRecent, emptyList()) { }
        setupHorizontal(binding.rvAlbum, emptyList()) { }
        setupHorizontal(binding.rvArtist, emptyList()) { }

        // 데이터 로드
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
        val todayList = home.todayRecommends.orEmpty()
        Log.e("HOME", "todayRecommends size=${todayList.size}")

        // 오늘의 추천곡
        if (todayList.isEmpty()) {
            binding.sectionToday.visibility = View.VISIBLE
            binding.tvTodayTitle.visibility = View.GONE
            binding.rvToday.adapter = todayBannerAdapter
        } else {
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

            binding.rvToday.adapter = HomeMusicAdapter(todayItems) { item ->
                openTrackDetail(item.musicId)
            }
        }

        // 최근 저장한 음악
        val recentItems = home.savedMusic.orEmpty().map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl,
                region = it.region
            )
        }
        setupHorizontal(binding.rvRecent, recentItems) { item ->
            openTrackDetail(item.musicId)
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
        setupHorizontal(binding.rvAlbum, albumItems) { item ->
            openAlbumDetail(item.musicId)
        }

        binding.tvArtistName.text = home.artistName

        // 아티스트 추천
        val artistItems = home.artistRecommends.orEmpty().map {
            HomeMusicItem(
                musicId = it.musicId.toLong(),
                title = it.title,
                artist = it.artist,
                thumbnailUrl = it.thumbnailUrl
            )
        }
        setupHorizontal(binding.rvArtist, artistItems) { item ->
            openTrackDetail(item.musicId)
        }
    }

    private fun openTrackDetail(musicId: Long) {
        val intent = Intent(requireContext(), TrackDetailActivity::class.java)
        intent.putExtra("musicId", musicId)
        startActivity(intent)
    }

    private fun openAlbumDetail(albumId: Long) {
        val intent = Intent(requireContext(), AlbumDetailActivity::class.java)
        intent.putExtra("albumId", albumId)
        startActivity(intent)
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
