package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.guru2.memody.R

class ArtistFragment : Fragment(R.layout.fragment_home_choice) {

    // 선택된 아티스트 이름만 관리
    private val selectedArtists = mutableListOf<String>()

    private lateinit var rvChips: RecyclerView
    private lateinit var btnNext: TextView
    private lateinit var chipAdapter: ArtistChipAdapter

    companion object {
        // 검색 화면에서 선택된 아티스트 전달용 key
        const val KEY_SELECTED_ARTIST_NAME = "selectedArtistName"

        // UX 규칙
        private const val MAX_SELECT = 9
        private const val MIN_NEXT = 2
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 이전 단계 선택값은 그대로 전달만
        val momentEnum = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()
        val moodEnum = arguments?.getString(RecommendArgs.KEY_MOOD).orEmpty()

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        btnNext = view.findViewById(R.id.btnNext)
        rvChips = view.findViewById(R.id.rvArtistChips)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        chipAdapter = ArtistChipAdapter(
            onAddClick = {
                // 최대 선택 수 초과 시 검색 진입 차단
                if (selectedArtists.size >= MAX_SELECT) showMaxMessage()
                else goToSearch()
            },
            onRemoveClick = { name ->
                selectedArtists.remove(name)
                renderChips()
                updateNextState()
            }
        )

        // 칩 배치 2열 고정
        rvChips.layoutManager = GridLayoutManager(requireContext(), 2)
        rvChips.adapter = chipAdapter

        // 선택/해제 시 불필요한 애니메이션 제거
        rvChips.itemAnimator = null

        // 중복 추가 방지
        if (rvChips.itemDecorationCount == 0) {
            val spacing = resources.getDimensionPixelSize(R.dimen.space_16)
            rvChips.addItemDecoration(GridSpacingItemDecoration(2, spacing))
        }

        observeFromSearch()
        renderChips()
        updateNextState()

        btnNext.setOnClickListener {
            // 최소 선택 수 미달 시 동작하지 않음
            if (selectedArtists.size < MIN_NEXT) return@setOnClickListener

            val args = Bundle().apply {
                putString(RecommendArgs.KEY_MOMENT, momentEnum)
                putString(RecommendArgs.KEY_MOOD, moodEnum)
                putStringArrayList(RecommendArgs.KEY_ARTISTS, ArrayList(selectedArtists))
            }
            findNavController().navigate(R.id.action_artistFragment_to_genreFragment, args)
        }
    }

    private fun observeFromSearch() {
        // 검색 화면에서 선택 결과 수신
        val handle = findNavController().currentBackStackEntry?.savedStateHandle ?: return
        handle.getLiveData<String>(KEY_SELECTED_ARTIST_NAME)
            .observe(viewLifecycleOwner) { name ->
                if (name.isNullOrBlank()) return@observe
                if (selectedArtists.contains(name)) return@observe
                if (selectedArtists.size >= MAX_SELECT) return@observe

                selectedArtists.add(name)
                renderChips()
                updateNextState()

                // 재사용 방지
                handle.remove<String>(KEY_SELECTED_ARTIST_NAME)
            }
    }

    private fun renderChips() {
        // 선택 리스트 기준으로만 렌더링
        chipAdapter.submit(selectedArtists)
    }

    private fun updateNextState() {
        // 다음 버튼 활성화 규칙
        val enabled = selectedArtists.size >= MIN_NEXT
        btnNext.isEnabled = enabled
        btnNext.isClickable = enabled
        btnNext.isFocusable = enabled
        btnNext.setBackgroundResource(
            if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled
        )
        btnNext.setTextColor(
            requireContext().getColor(if (enabled) R.color.white else R.color.gray_30)
        )
    }

    private fun goToSearch() {
        // 검색 결과는 savedStateHandle로만 되돌려받음
        findNavController().navigate(R.id.action_artistFragment_to_artistSearchFragment)
    }

    private fun showMaxMessage() {
        Snackbar.make(requireView(), "최대 9명까지 선택 가능해요.", Snackbar.LENGTH_SHORT).show()
    }
}
