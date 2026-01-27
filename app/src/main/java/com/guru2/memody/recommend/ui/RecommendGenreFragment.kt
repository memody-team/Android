package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentHomeGenreBinding
import com.guru2.memody.onboarding.ArtistGridAdapter
import com.guru2.memody.onboarding.ArtistItem
import com.guru2.memody.onboarding.GridSpacingDecoration
import java.util.ArrayList

class RecommendGenreFragment : Fragment(R.layout.fragment_home_genre) {

    private var _binding: FragmentHomeGenreBinding? = null
    private val binding get() = _binding!!

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var adapter: ArtistGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeGenreBinding.bind(view)

        // 이전 단계 선택값은 그대로 이어서 전달
        val momentEnum = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()
        val moodEnum = arguments?.getString(RecommendArgs.KEY_MOOD).orEmpty()
        val artists = arguments?.getStringArrayList(RecommendArgs.KEY_ARTISTS) ?: arrayListOf()

        val nav = findNavController()

        fun setCtaEnabled(enabled: Boolean) {
            // CTA 상태는 한 군데에서만 토글
            binding.btnDone.isEnabled = enabled
            binding.btnDone.isClickable = enabled
            binding.btnDone.isFocusable = enabled
            binding.btnDone.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            binding.btnDone.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        // 최소 선택 수 충족 전까지 진행 불가
        setCtaEnabled(false)

        binding.ivBack.setOnClickListener { nav.popBackStack() }

        // 장르 카드는 3열 고정
        binding.rv.layoutManager = GridLayoutManager(requireContext(), 3)
        val h = resources.getDimensionPixelSize(R.dimen.grid_h)
        val v = resources.getDimensionPixelSize(R.dimen.grid_v)
        if (binding.rv.itemDecorationCount == 0) {
            binding.rv.addItemDecoration(GridSpacingDecoration(3, h, v))
        }

        adapter = ArtistGridAdapter { selectedCount ->
            // 장르는 2개 이상 선택해야 완료 버튼 활성화
            setCtaEnabled(selectedCount >= 2)
        }
        binding.rv.adapter = adapter

        // 장르 목록은 서버 규격 id 기준으로 고정 제공
        adapter.submit(genreList)

        binding.btnDone.setOnClickListener {
            if (!binding.btnDone.isEnabled) return@setOnClickListener

            // 선택값은 csv 기반이라 여기서는 리스트로만 변환해 전달
            val selectedGenres = ArrayList(adapter.getSelectedIdsCsv().split(","))

            val args = Bundle().apply {
                putString(RecommendArgs.KEY_MOMENT, momentEnum)
                putString(RecommendArgs.KEY_MOOD, moodEnum)
                putStringArrayList(RecommendArgs.KEY_ARTISTS, artists)
                putStringArrayList(RecommendArgs.KEY_GENRES, selectedGenres)
            }

            nav.navigate(R.id.action_genreFragment_to_resultFragment, args)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // 서버 규격 id 기준
    private val genreList = listOf(
        ArtistItem("POP", "팝 (Pop)", imageRes = R.drawable.image4),
        ArtistItem("KPOP", "K-Pop", imageRes = R.drawable.image5),
        ArtistItem("HIPHOP", "힙합 / 랩", imageRes = R.drawable.image6),
        ArtistItem("RNB", "R&B / 소울", imageRes = R.drawable.image7),
        ArtistItem("INDIE", "인디 / 얼터너티브", imageRes = R.drawable.image8),
        ArtistItem("ROCK", "록 / 메탈", imageRes = R.drawable.image9),
        ArtistItem("ELECTRONIC", "일렉트로닉 / EDM", imageRes = R.drawable.image10),
        ArtistItem("JAZZ", "재즈", imageRes = R.drawable.image11),
        ArtistItem("CLASSIC", "클래식", imageRes = R.drawable.image12),
        ArtistItem("OST", "OST / 영화음악", imageRes = R.drawable.image13),
        ArtistItem("LOFI", "로파이 / 칠", imageRes = R.drawable.image14),
        ArtistItem("TROT", "트로트", imageRes = R.drawable.image15)
    )
}