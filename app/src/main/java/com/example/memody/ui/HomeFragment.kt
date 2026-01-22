package com.example.memody.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.adapter.HomeMusicAdapter
import com.example.memody.model.HomeMusicItem
import com.example.memody.R
import com.example.memody.ui.RecentListFragment
import com.example.memody.adapter.TodayBannerAdapter
import com.example.memody.databinding.ActivityMainBinding
import com.example.memody.databinding.FragmentHomeBinding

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

        // ============================
        // 1) 오늘의 추천곡 = 배너
        // ============================
        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            adapter = TodayBannerAdapter(
                onClickGo = {
                    startActivity(Intent(requireContext(), RecommendOnboardingActivity::class.java))
                }
            )
            isNestedScrollingEnabled = false
        }

        // ============================
        // 2) 더미 리스트
        // ============================
        val dummyList = listOf(
            HomeMusicItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_1),
            HomeMusicItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_2),
            HomeMusicItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_3),
            HomeMusicItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_1),
        )

        // ============================
        // 3) 섹션별 클릭 이동 다르게 설정
        // ============================

        // 최근 저장한 곡 -> 곡 상세
        setupHorizontal(binding.rvRecent, dummyList) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 이런 앨범은 어때요 -> 앨범 상세
        setupHorizontal(binding.rvAlbum, dummyList) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AlbumDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 아티스트 추천 -> 곡 상세 or 아티스트 상세 (원하는대로)
        setupHorizontal(binding.rvArtist, dummyList) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // ============================
        // 4) 꺽새(>) 클릭 이동
        // ============================

        // 최근 저장한 곡 전체보기
        binding.imgRecentChevron.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RecentListFragment())
                .addToBackStack(null)
                .commit()
        }

        // 아티스트 전체보기(제니 곡 리스트)
        binding.imgArtistChevron.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ArtistDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        // 아티스트 섹션 전체 클릭도 이동 가능
        binding.sectionArtist.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ArtistDetailFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    // ============================
    // 공통 가로 리스트 세팅 함수
    // ============================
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

