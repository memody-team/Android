package com.example.memody.recommend.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memody.R
import com.example.memody.databinding.FragmentRecommendResultBinding
import com.example.memody.recommend.TrackItem

class ResultFragment : Fragment() {

    private var _binding: FragmentRecommendResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecommendResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val list = listOf(
            TrackItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_1),
            TrackItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_2),
            TrackItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_3),
            TrackItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_1),
            TrackItem("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_2),
        )

        binding.rvTracks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTracks.adapter = ResultTrackAdapter(list)

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnFinish.setOnClickListener {
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
