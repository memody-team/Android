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

    private val selectedArtists = mutableListOf<String>()

    private lateinit var rvChips: RecyclerView
    private lateinit var btnNext: TextView
    private lateinit var chipAdapter: ArtistChipAdapter

    companion object {
        const val KEY_SELECTED_ARTIST_NAME = "selectedArtistName"
        private const val MAX_SELECT = 9
        private const val MIN_NEXT = 2
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val momentEnum = arguments?.getString(RecommendArgs.KEY_MOMENT).orEmpty()
        val moodEnum = arguments?.getString(RecommendArgs.KEY_MOOD).orEmpty()

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        btnNext = view.findViewById(R.id.btnNext)
        rvChips = view.findViewById(R.id.rvArtistChips)

        ivBack.setOnClickListener { findNavController().popBackStack() }

        chipAdapter = ArtistChipAdapter(
            onAddClick = {
                if (selectedArtists.size >= MAX_SELECT) showMaxMessage()
                else goToSearch()
            },
            onRemoveClick = { name ->
                selectedArtists.remove(name)
                renderChips()
                updateNextState()
            }
        )

        rvChips.layoutManager = GridLayoutManager(requireContext(), 2)
        rvChips.adapter = chipAdapter
        rvChips.itemAnimator = null

        if (rvChips.itemDecorationCount == 0) {
            val spacing = resources.getDimensionPixelSize(R.dimen.space_16)
            rvChips.addItemDecoration(GridSpacingItemDecoration(2, spacing))
        }

        observeFromSearch()
        renderChips()
        updateNextState()

        btnNext.setOnClickListener {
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
        val handle = findNavController().currentBackStackEntry?.savedStateHandle ?: return
        handle.getLiveData<String>(KEY_SELECTED_ARTIST_NAME)
            .observe(viewLifecycleOwner) { name ->
                if (name.isNullOrBlank()) return@observe
                if (selectedArtists.contains(name)) return@observe
                if (selectedArtists.size >= MAX_SELECT) return@observe

                selectedArtists.add(name)
                renderChips()
                updateNextState()
                handle.remove<String>(KEY_SELECTED_ARTIST_NAME)
            }
    }

    private fun renderChips() {
        chipAdapter.submit(selectedArtists)
    }

    private fun updateNextState() {
        val enabled = selectedArtists.size >= MIN_NEXT
        btnNext.isEnabled = enabled
        btnNext.isClickable = enabled
        btnNext.isFocusable = enabled
        btnNext.setBackgroundResource(if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled)
        btnNext.setTextColor(requireContext().getColor(if (enabled) R.color.white else R.color.gray_30))
    }

    private fun goToSearch() {
        findNavController().navigate(R.id.action_artistFragment_to_artistSearchFragment)
    }

    private fun showMaxMessage() {
        Snackbar.make(requireView(), "최대 9명까지 선택 가능해요.", Snackbar.LENGTH_SHORT).show()
    }
}
