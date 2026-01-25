package com.guru2.memody.recommend.ui

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.guru2.memody.R

class ArtistFragment : Fragment(R.layout.fragment_home_choice) {

    private val selected = mutableListOf<String>() // 최대 9명

    private lateinit var btnNext: TextView

    private lateinit var slot1: FrameLayout
    private lateinit var slot2: FrameLayout

    private lateinit var ivPlus1: ImageView
    private lateinit var ivPlus2: ImageView
    private lateinit var tvArtist1: TextView
    private lateinit var tvArtist2: TextView
    private lateinit var ivRemove1: ImageView
    private lateinit var ivRemove2: ImageView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        btnNext = view.findViewById(R.id.btnNext)

        slot1 = view.findViewById(R.id.slot1)
        slot2 = view.findViewById(R.id.slot2)

        ivPlus1 = view.findViewById(R.id.ivPlus1)
        ivPlus2 = view.findViewById(R.id.ivPlus2)
        tvArtist1 = view.findViewById(R.id.tvArtist1)
        tvArtist2 = view.findViewById(R.id.tvArtist2)
        ivRemove1 = view.findViewById(R.id.ivRemove1)
        ivRemove2 = view.findViewById(R.id.ivRemove2)

        setNextEnabled(false)
        renderSlots()

        ivBack.setOnClickListener { findNavController().popBackStack() }

        // 검색 화면에서 선택된 값 받기
        findNavController().currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("selectedArtistName")
            ?.observe(viewLifecycleOwner) { name ->
                if (name.isNullOrBlank()) return@observe
                if (selected.contains(name)) return@observe
                if (selected.size >= 9) return@observe

                selected.add(name)
                renderSlots()
                setNextEnabled(selected.size >= 2)

                findNavController().currentBackStackEntry
                    ?.savedStateHandle
                    ?.remove<String>("selectedArtistName")
            }

        // 빈/채워진 슬롯 모두 클릭하면 검색 페이지로 이동
        slot1.setOnClickListener { goSearch() }
        slot2.setOnClickListener { goSearch() }

        ivRemove1.setOnClickListener { removeAt(0) }
        ivRemove2.setOnClickListener { removeAt(1) }

        btnNext.setOnClickListener {
            if (selected.size < 2) return@setOnClickListener
            val args = Bundle().apply {
                putStringArrayList("selectedArtists", ArrayList(selected))
            }
            findNavController().navigate(R.id.action_artistFragment_to_genreFragment, args)
        }
    }

    private fun goSearch() {
        findNavController().navigate(R.id.action_artistFragment_to_artistSearchFragment)
    }

    private fun removeAt(index: Int) {
        if (index < 0 || index >= selected.size) return
        selected.removeAt(index)
        renderSlots()
        setNextEnabled(selected.size >= 2)
    }

    private fun renderSlots() {
        bindSlot(selected.getOrNull(0), slot1, ivPlus1, tvArtist1, ivRemove1)
        bindSlot(selected.getOrNull(1), slot2, ivPlus2, tvArtist2, ivRemove2)
    }

    private fun bindSlot(
        artist: String?,
        slot: FrameLayout,
        ivPlus: ImageView,
        tvArtist: TextView,
        ivRemove: ImageView
    ) {
        if (artist.isNullOrBlank()) {
            slot.setBackgroundResource(R.drawable.bg_artist_slot)
            ivPlus.visibility = View.VISIBLE
            tvArtist.visibility = View.GONE
            ivRemove.visibility = View.GONE
        } else {
            slot.setBackgroundResource(R.drawable.bg_artist_slot_selected)
            ivPlus.visibility = View.GONE
            tvArtist.visibility = View.VISIBLE
            ivRemove.visibility = View.VISIBLE
            tvArtist.text = artist
        }
    }

    private fun setNextEnabled(enabled: Boolean) {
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
}
