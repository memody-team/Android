package com.guru2.memody.onboarding

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.util.SessionStore
import kotlinx.coroutines.launch

class OnboardingGenreFragment : Fragment(R.layout.fragment_onboarding_genre) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var adapter: ArtistGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        val btnDone = view.findViewById<TextView>(R.id.btnDone)

        fun setCtaEnabled(enabled: Boolean) {
            btnDone.isEnabled = enabled
            btnDone.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnDone.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }

        rv.layoutManager = GridLayoutManager(requireContext(), 3)
        val h = resources.getDimensionPixelSize(R.dimen.grid_h)
        val v = resources.getDimensionPixelSize(R.dimen.grid_v)
        rv.addItemDecoration(GridSpacingDecoration(3, h, v))

        adapter = ArtistGridAdapter { selectedCount ->
            setCtaEnabled(selectedCount >= 3)
        }
        rv.adapter = adapter
        adapter.submit(genreList)

        btnDone.setOnClickListener {
            if (!btnDone.isEnabled) return@setOnClickListener

            val userId = SessionStore.getUserId(requireContext()) ?: return@setOnClickListener
            val genreCsv = adapter.getSelectedNamesCsv().trim()
            if (genreCsv.isBlank()) return@setOnClickListener

            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.instance.patchGenre(
                        genreCsv = genreCsv,
                        userId = userId
                    )

                    if (res.isSuccessful) {
                        // 온보딩 완료 화면으로 이동
                        nav.navigate(R.id.action_genre_to_done)
                    } else {
                        setCtaEnabled(true)
                    }
                } catch (e: Exception) {
                    setCtaEnabled(true)
                }
            }
        }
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
