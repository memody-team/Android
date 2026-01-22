package com.example.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memody.R
import com.example.memody.ui.TrackDetailFragment
import com.example.memody.model.TrackItem
import com.example.memody.adapter.TrackListAdapter
import com.example.memody.databinding.FragmentAlbumDetailBinding

class AlbumDetailFragment : Fragment() {

    private var _binding: FragmentAlbumDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAlbumDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 더미 데이터
        binding.imgAlbum.setImageResource(R.drawable.dummy_cover_1)
        binding.tvAlbumName.text = "앨범명"
        binding.tvAlbumArtist.text = "아티스트명"

        val dummyTracks = listOf(
            TrackItem("with the IE (way up)", "제니", R.drawable.dummy_cover_1),
            TrackItem("with the IE (way up)", "제니", R.drawable.dummy_cover_2),
            TrackItem("with the IE (way up)", "제니", R.drawable.dummy_cover_3),
            TrackItem("with the IE (way up)", "제니", R.drawable.dummy_cover_1),
        )

        binding.rvTracks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTracks.adapter = TrackListAdapter(dummyTracks) { clicked ->
            // 곡 상세 이동
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrackDetailFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
