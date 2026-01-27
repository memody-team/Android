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

        // CTA 상태(활성/비활성) 변경을 한 곳에서 관리
        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        // 최초 진입 시 선택 전이므로 비활성
        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }

        // 아티스트 선택 그리드 구성 (3열)
        rv.layoutManager = GridLayoutManager(requireContext(), 3)
        val h = resources.getDimensionPixelSize(R.dimen.grid_h)
        val v = resources.getDimensionPixelSize(R.dimen.grid_v)
        rv.addItemDecoration(GridSpacingDecoration(3, h, v))

        // 3명 이상 선택 시 다음 버튼 활성화
        adapter = ArtistGridAdapter { selectedCount ->
            setCtaEnabled(selectedCount >= 3)
        }
        rv.adapter = adapter

        // 선택 UI 고정 리스트
        adapter.submit(artists)

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            // 사용자 식별값이 없는 상태에서는 다음 단계로 진행하지 않음
            val userId = SessionStore.getUserId(requireContext()) ?: return@setOnClickListener

            // 선택된 아티스트를 서버 요청 형식(csv)으로 구성
            val artistCsv = adapter.getSelectedNamesCsv().trim()
            if (artistCsv.isBlank()) return@setOnClickListener

            // 중복 요청 방지: 요청 중에는 CTA 비활성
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
                        // 실패 시 재시도 가능하도록 복구
                        setCtaEnabled(true)
                    }
                } catch (e: Exception) {
                    // 네트워크/예외 발생 시에도 사용자가 다시 시도할 수 있도록 복구
                    setCtaEnabled(true)
                }
            }
        }
    }

    // 서버 전송용 ID는 대문자 규격을 사용
    private val artists = listOf(
        ArtistItem("taylor_swift", "Taylor Swift", imageRes = R.drawable.image16),
        ArtistItem("newjeans", "NewJeans", imageRes = R.drawable.image20),
        ArtistItem("seventeen", "세븐틴", imageRes = R.drawable.image25),

        ArtistItem("yoasobi", "YOASOBI", imageRes = R.drawable.image17),
        ArtistItem("rose", "ROSE", imageRes = R.drawable.image22),
        ArtistItem("baekyerin", "백예린", imageRes = R.drawable.image26),

        ArtistItem("illit", "ILLIT", imageRes = R.drawable.image18),
        ArtistItem("the_cardigans", "카더가든", imageRes = R.drawable.image21),
        ArtistItem("iu", "아이유", imageRes = R.drawable.image24),

        ArtistItem("official_higedandism", "OFFICIAL HIGEDANDISM", imageRes = R.drawable.image19),
        ArtistItem("jannabi", "잔나비", imageRes = R.drawable.image23),
        ArtistItem("katseye", "KATSEYE", imageRes = R.drawable.image27)
    )
}