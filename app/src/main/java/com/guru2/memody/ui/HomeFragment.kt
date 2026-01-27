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

    // ViewBinding
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // 오늘의 추천 영역에서 사용하는 배너 어댑터
    private lateinit var todayBannerAdapter: TodayBannerAdapter

    // 홈 최초 진입 시에만 로딩 오버레이를 보여주기 위한 플래그
    private var isFirstLoad = true

    private val recommendLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                fetchHome() // 추천 플로우 후 홈 데이터 재요청(이때는 로딩 오버레이 미표시)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Fragment ViewBinding 초기화
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 오늘의 추천 섹션 기본 숨김
        binding.sectionToday.visibility = View.GONE

        // 검색 화면 이동
        binding.imgSearch.setOnClickListener {
            startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
        }

        // 최근 들은 음악 전체 보기
        binding.imgRecentChevron.setOnClickListener {
            startActivity(Intent(requireContext(), RecentMusicActivity::class.java))
        }

        // 아티스트 상세 화면 이동
        binding.imgArtistChevron.setOnClickListener {
            val intent = Intent(context, ArtistDetailActivity::class.java)
            startActivity(intent)
        }

        // 오늘의 추천이 없을 때 보여줄 배너 어댑터
        todayBannerAdapter = TodayBannerAdapter(
            onClickGo = {
                recommendLauncher.launch(
                    Intent(requireContext(), RecommendOnboardingActivity::class.java)
                )
            }
        )

        // 오늘의 추천 RecyclerView
        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            isNestedScrollingEnabled = false
        }

        // 초기 상태: 빈 리스트로 RecyclerView 세팅
        setupHorizontal(binding.rvRecent, emptyList()) { }
        setupHorizontal(binding.rvAlbum, emptyList()) { }
        setupHorizontal(binding.rvArtist, emptyList()) { }

        // 홈 데이터 로드
        fetchHome()
    }

    private fun showLoading(show: Boolean) {
        binding.loadingOverlay.visibility = if (show) View.VISIBLE else View.GONE
    }

    // 홈 화면 데이터 API 호출
    private fun fetchHome() {
        viewLifecycleOwner.lifecycleScope.launch {

            // 최초 진입 시에만 로딩 오버레이 표시
            if (isFirstLoad) {
                showLoading(true)
            }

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
            } finally {
                if (isFirstLoad) {
                    showLoading(false)
                    isFirstLoad = false
                }
            }
        }
    }

    // 서버에서 받은 HomeDto 데이터를 UI에 바인딩
    private fun bindHome(home: HomeDto) {
        val todayList = home.todayRecommends.orEmpty()
        Log.e("HOME", "todayRecommends size=${todayList.size}")

        // 오늘의 추천곡 영역
        if (todayList.isEmpty()) {
            // 추천 데이터가 없을 경우: 배너 노출
            binding.sectionToday.visibility = View.VISIBLE
            binding.tvTodayTitle.visibility = View.GONE
            binding.rvToday.adapter = todayBannerAdapter
        } else {
            // 추천 데이터가 있을 경우: 음악 리스트 노출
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

        // 추천 아티스트 이름 표시
        binding.tvArtistName.text = home.artistName

        // 아티스트 추천 음악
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

    // 트랙 상세 화면 이동
    private fun openTrackDetail(musicId: Long) {
        val intent = Intent(requireContext(), TrackDetailActivity::class.java)
        intent.putExtra("musicId", musicId)
        startActivity(intent)
    }

    // 앨범 상세 화면 이동
    private fun openAlbumDetail(albumId: Long) {
        val intent = Intent(requireContext(), AlbumDetailActivity::class.java)
        intent.putExtra("albumId", albumId)
        startActivity(intent)
    }

    // 가로 RecyclerView 공통 세팅 함수
    private fun setupHorizontal(
        rv: RecyclerView,
        list: List<HomeMusicItem>,
        onClickItem: (HomeMusicItem) -> Unit
    ) {
        rv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv.adapter = HomeMusicAdapter(list, onClickItem)
        rv.isNestedScrollingEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Fragment View 해제 시 binding null 처리
        _binding = null
    }
}
