package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.onboarding.ArtistGridAdapter
import com.guru2.memody.onboarding.ArtistItem
import com.guru2.memody.onboarding.GridSpacingDecoration

class GenreFragment : Fragment(R.layout.fragment_home_genre) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var adapter: ArtistGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val momentEnum = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()
        val moodEnum = arguments?.getString(RecommendArgs.KEY_MOOD).orEmpty()
        val artists = arguments?.getStringArrayList(RecommendArgs.KEY_ARTISTS) ?: arrayListOf()

        val nav = findNavController()

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        val btnDone = view.findViewById<TextView>(R.id.btnDone)

        fun setCtaEnabled(enabled: Boolean) {
            btnDone.isEnabled = enabled
            btnDone.isClickable = enabled
            btnDone.isFocusable = enabled
            btnDone.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnDone.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }

        rv.layoutManager = GridLayoutManager(requireContext(), 3)
        val h = resources.getDimensionPixelSize(R.dimen.grid_h)
        val v = resources.getDimensionPixelSize(R.dimen.grid_v)
        if (rv.itemDecorationCount == 0) {
            rv.addItemDecoration(GridSpacingDecoration(3, h, v))
        }

        adapter = ArtistGridAdapter { selectedCount ->
            setCtaEnabled(selectedCount >= 2)
        }
        rv.adapter = adapter
        adapter.submit(genreList)

        btnDone.setOnClickListener {
            if (!btnDone.isEnabled) return@setOnClickListener

            // 서버로 보낼 genreNames (표시명 그대로 사용)
            val selectedGenreNames = adapter.getSelectedIds()
                .mapNotNull { id -> genreList.firstOrNull { it.id == id }?.name }

            val args = Bundle().apply {
                putString(RecommendArgs.KEY_MOMENT, momentEnum)
                putString(RecommendArgs.KEY_MOOD, moodEnum)
                putStringArrayList(RecommendArgs.KEY_ARTISTS, artists)
                putStringArrayList(RecommendArgs.KEY_GENRES, ArrayList(selectedGenreNames))
            }

            nav.navigate(R.id.action_genreFragment_to_resultFragment, args)
        }
    }

    // name을 서버에 보내는 값으로 사용 (명세 예시와 맞게)
    private val genreList = listOf(
        ArtistItem("pop", "팝", imageRes = R.drawable.image4),
        ArtistItem("kpop", "K-Pop", imageRes = R.drawable.image5),
        ArtistItem("hiphop", "힙합 / 랩", imageRes = R.drawable.image6),
        ArtistItem("rnb", "R&B / 소울", imageRes = R.drawable.image7),
        ArtistItem("indie", "인디 / 얼터너티브", imageRes = R.drawable.image8),
        ArtistItem("rock", "록 / 메탈", imageRes = R.drawable.image9),
        ArtistItem("edm", "일렉트로닉", imageRes = R.drawable.image10),
        ArtistItem("jazz", "재즈", imageRes = R.drawable.image11),
        ArtistItem("classic", "클래식", imageRes = R.drawable.image12),
        ArtistItem("ost", "OST / 영화음악", imageRes = R.drawable.image13),
        ArtistItem("lofi", "로파이 / 칠", imageRes = R.drawable.image14),
        ArtistItem("trot", "트로트", imageRes = R.drawable.image15)
    )
}
