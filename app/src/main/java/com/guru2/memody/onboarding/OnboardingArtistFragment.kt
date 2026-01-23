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

class OnboardingArtistFragment : Fragment(R.layout.fragment_onboarding_artist) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var adapter: ArtistGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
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

        // 여기 리스트는 “선택 UI용 고정 데이터”라 기획 데이터
        adapter.submit(artists)

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            val userId = SessionStore.getUserId(requireContext()) ?: return@setOnClickListener

            val artistCsv = adapter.getSelectedNamesCsv().trim()
            if (artistCsv.isBlank()) return@setOnClickListener

            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.instance.patchArtist(
                        artistCsv = artistCsv,
                        userId = userId
                    )

                    if (res.isSuccessful) {
                        nav.navigate(R.id.action_artist_to_genre)
                    } else {
                        setCtaEnabled(true)
                    }
                } catch (e: Exception) {
                    setCtaEnabled(true)
                }
            }
        }
    }

    // 명세 16명
    private val artists = listOf(
        ArtistItem("iu", "아이유", imageRes = null),
        ArtistItem("newjeans", "NewJeans", imageRes = null),
        ArtistItem("seventeen", "세븐틴", imageRes = null),
        ArtistItem("gidle", "(여자)아이들", imageRes = null),
        ArtistItem("taylor", "Taylor Swift", imageRes = null),
        ArtistItem("billie", "Billie Eilish", imageRes = null),
        ArtistItem("ariana", "Ariana Grande", imageRes = null),
        ArtistItem("weeknd", "The Weeknd", imageRes = null),
        ArtistItem("silica", "실리카겔", imageRes = null),
        ArtistItem("yerin", "백예린", imageRes = null),
        ArtistItem("akmu", "AKMU", imageRes = null),
        ArtistItem("lauv", "Lauv", imageRes = null),
        ArtistItem("yoasobi", "YOASOBI", imageRes = null),
        ArtistItem("olivia", "Olivia Rodrigo", imageRes = null),
        ArtistItem("ive", "IVE", imageRes = null),
        ArtistItem("zico", "ZICO", imageRes = null)
    )
}
