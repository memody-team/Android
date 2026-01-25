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

class RecommendGenreFragment : Fragment(R.layout.fragment_home_genre) {

    private var _binding: FragmentHomeGenreBinding? = null
    private val binding get() = _binding!!

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var adapter: ArtistGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeGenreBinding.bind(view)

        val nav = findNavController()

        fun setCtaEnabled(enabled: Boolean) {
            binding.btnDone.isEnabled = enabled
            binding.btnDone.isClickable = enabled
            binding.btnDone.isFocusable = enabled
            binding.btnDone.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            binding.btnDone.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        setCtaEnabled(false)

        binding.ivBack.setOnClickListener { nav.popBackStack() }

        binding.rv.layoutManager = GridLayoutManager(requireContext(), 3)
        val h = resources.getDimensionPixelSize(R.dimen.grid_h)
        val v = resources.getDimensionPixelSize(R.dimen.grid_v)
        if (binding.rv.itemDecorationCount == 0) {
            binding.rv.addItemDecoration(GridSpacingDecoration(3, h, v))
        }

        adapter = ArtistGridAdapter { selectedCount ->
            // 추천 플로우: 2개 이상
            setCtaEnabled(selectedCount >= 2)
        }
        binding.rv.adapter = adapter
        adapter.submit(genreList)

        binding.btnDone.setOnClickListener {
            if (!binding.btnDone.isEnabled) return@setOnClickListener
            nav.navigate(R.id.action_genreFragment_to_resultFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private val genreList = listOf(
        ArtistItem("pop", "팝 (Pop)", imageRes = R.drawable.image4),
        ArtistItem("kpop", "K-Pop", imageRes = R.drawable.image5),
        ArtistItem("hiphop", "힙합 / 랩", imageRes = R.drawable.image6),
        ArtistItem("rnb", "R&B / 소울", imageRes = R.drawable.image7),
        ArtistItem("indie", "인디 / 얼터너티브", imageRes = R.drawable.image8),
        ArtistItem("rock", "록 / 메탈", imageRes = R.drawable.image9),
        ArtistItem("edm", "일렉트로닉 / EDM", imageRes = R.drawable.image10),
        ArtistItem("jazz", "재즈", imageRes = R.drawable.image11),
        ArtistItem("classic", "클래식", imageRes = R.drawable.image12),
        ArtistItem("ost", "OST / 영화음악", imageRes = R.drawable.image13),
        ArtistItem("lofi", "로파이 / 칠", imageRes = R.drawable.image14),
        ArtistItem("trot", "트로트", imageRes = R.drawable.image15)
    )
}
