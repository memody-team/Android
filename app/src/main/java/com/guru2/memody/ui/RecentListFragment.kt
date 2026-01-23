package com.guru2.memody.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.R
import com.guru2.memody.model.RecentListUiItem
import com.guru2.memody.adapter.RecentListAdapter
import com.guru2.memody.databinding.FragmentRecentListBinding

class RecentListFragment : Fragment() {

    private var _binding: FragmentRecentListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val dummyList = listOf(
            RecentListUiItem.DateHeader("2026.01.08"),
            RecentListUiItem.TrackItem(
                title = "with the IE (way up)",
                artist = "제니",
                coverResId = R.drawable.dummy_cover_1,
                tag = "마포구"
            ),
            RecentListUiItem.TrackItem(
                title = "with the IE (way up)",
                artist = "제니",
                coverResId = R.drawable.dummy_cover_2,
                tag = "마포구"
            ),

            RecentListUiItem.DateHeader("2026.01.07"),
            RecentListUiItem.TrackItem(
                title = "with the IE (way up)",
                artist = "제니",
                coverResId = R.drawable.dummy_cover_3,
                tag = "마포구"
            )
        )

        binding.rvRecentList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentList.adapter = RecentListAdapter(items = dummyList) { clicked ->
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