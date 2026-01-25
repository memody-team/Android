package com.guru2.memody.library


import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.guru2.memody.R
import com.guru2.memody.adapter.LikedMusicAdapter
import com.guru2.memody.adapter.MyRecordAdapter
import com.guru2.memody.databinding.FragmentLibraryBinding
import com.guru2.memody.model.MusicListResponseDto
import com.guru2.memody.model.MyRecordResponseDto
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.record.MapFragment.Mode
import kotlinx.coroutines.launch

class LibraryFragment : Fragment() {
    private var currentMode: Mode = Mode.PIN
    enum class Mode { PIN, LIKE }
    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadPinnedMusic()

        binding.btnPinned.setOnClickListener {
            if (currentMode != Mode.PIN) {
                currentMode = Mode.PIN
                updateTabStyle(isMyPin = true)
                loadPinnedMusic()
            }
        }

        binding.btnLiked.setOnClickListener {
            if (currentMode != Mode.LIKE) {
                currentMode = Mode.LIKE
                updateTabStyle(isMyPin = false)
                loadLikedMusic()
            }
        }
    }

    private fun loadPinnedMusic() {
        lifecycleScope.launch {
            try{
                val response = RetrofitClient.instance.getMyPin()
                if(response.isSuccessful){
                    val data = response.body()
                    setupRecyclerView(data ?: emptyList())
                }
            }catch (e: Exception){
                Log.e("NetWork Error", "통신 실패", e)
            }
        }

    }

    private fun loadLikedMusic() {
        lifecycleScope.launch {
            try{
                val response = RetrofitClient.instance.getLikedMusic()
                if(response.isSuccessful){
                    val data = response.body()
                    setupLikedRecyclerView(data ?: emptyList())
                }
            }catch (e: Exception){
                Log.e("NetWork Error", "통신 실패", e)
            }
        }
    }

    private fun updateTabStyle(isMyPin: Boolean) {
        if (isMyPin) {
            binding.btnPinned.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.btnPinned.setTextColor(Color.WHITE)

            binding.btnLiked.setBackgroundResource(0)
            binding.btnLiked.setTextColor(Color.parseColor("#8E8E93"))
        } else {
            binding.btnPinned.setBackgroundResource(0)
            binding.btnPinned.setTextColor(Color.parseColor("#8E8E93"))

            binding.btnLiked.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.btnLiked.setTextColor(Color.WHITE)
        }
    }

    private fun setupLikedRecyclerView(items: List<MusicListResponseDto>) {
        binding.rvLibrary.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = LikedMusicAdapter(items) { item ->
                Toast.makeText(context, "${item.name} 삭제 클릭됨", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView(items: List<MyRecordResponseDto>) {
        binding.rvLibrary.apply {
            layoutManager = LinearLayoutManager(context)

            adapter = MyRecordAdapter(items) { action, item ->
                when (action) {
                    "EDIT" -> Toast.makeText(context, "${item.title} 수정", Toast.LENGTH_SHORT).show()
                    "DELETE" -> Toast.makeText(context, "${item.title} 삭제", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}