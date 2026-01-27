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
import com.guru2.memody.R
import com.guru2.memody.adapter.LikedMusicAdapter
import com.guru2.memody.adapter.MyRecordAdapter
import com.guru2.memody.databinding.FragmentLibraryBinding
import com.guru2.memody.model.MusicListResponseDto
import com.guru2.memody.model.MyRecordResponseDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class LibraryFragment : Fragment() {
    // 현재 보기 모드 확인 (PIN = 핀한 음악, LIKE = 좋아요한 음악)
    private var currentMode: Mode = Mode.PIN
    enum class Mode { PIN, LIKE }

    // 라이브러리 프레그먼트가 들어갈 바인딩 변수 선언
    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    private lateinit var likedMusicList: MutableList<MusicListResponseDto>
    private lateinit var likedAdapter: LikedMusicAdapter
    private lateinit var pinnedMusicList: MutableList<MyRecordResponseDto>
    private lateinit var pinnedAdapter: MyRecordAdapter



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 화면이 생성되면 기본 화면(핀한 음악)을 띄워줌
        loadPinnedMusic()

        // 핀한 음악 보기 버튼 클릭 리스너
        binding.btnPinned.setOnClickListener {
            if (currentMode != Mode.PIN) {
                currentMode = Mode.PIN
                updateTabStyle(isMyPin = true)
                loadPinnedMusic()
            }
        }

        // 좋아요한 음악 보기 버튼 클릭 리스너
        binding.btnLiked.setOnClickListener {
            if (currentMode != Mode.LIKE) {
                currentMode = Mode.LIKE
                updateTabStyle(isMyPin = false)
                loadLikedMusic()
            }
        }
    }

    // 핀한 음악 불러오기
    private fun loadPinnedMusic() {
        lifecycleScope.launch {
            try{
                val response = RetrofitClient.instance.getMyPin()
                if(response.isSuccessful){
                    val data = response.body()
                    setupRecyclerView(data ?: emptyList())
                }
            }catch (e: Exception){
                // http 요청 실패 시 로그 및 사용자에게 알려 주기
                Toast.makeText(context, "데이터를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                Log.e("NetWork Error", "통신 실패", e)
            }
        }

    }

    // 좋아요한 음악 불러오기
    private fun loadLikedMusic() {
        lifecycleScope.launch {
            try{
                val response = RetrofitClient.instance.getLikedMusic()
                if(response.isSuccessful){
                    val data = response.body()
                    setupLikedRecyclerView(data ?: emptyList())
                }
            }catch (e: Exception){
                // http 요청 실패 시 로그 및 사용자에게 알려 주기
                Toast.makeText(context, "데이터를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                Log.e("NetWork Error", "통신 실패", e)
            }
        }
    }

    // 선택된 모드에 따라 상단 탭 스타일 변경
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

    // likedMusicAdapter를 통해 화면 뿌리기 (좋아요한 음악)
    private fun setupLikedRecyclerView(items: List<MusicListResponseDto>) {
        likedMusicList = items.toMutableList() // 리스트를 Mutable로 변환
        likedAdapter = LikedMusicAdapter(likedMusicList) { item ->
            removeLikedMusic(item) // Adapter 클릭 시 API 호출
        }

        binding.rvLibrary.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = likedAdapter
        }
    }

    // myRecordAdapter를 통해 화면 뿌리기 (핀한 음악)
    private fun setupRecyclerView(items: List<MyRecordResponseDto>) {
        pinnedMusicList = items.toMutableList()
        pinnedAdapter = MyRecordAdapter(pinnedMusicList) { action, item ->
            when (action) {
                "EDIT" -> Toast.makeText(context, "${item.title} 수정", Toast.LENGTH_SHORT).show()
                "DELETE" -> removePinnedMusic(item) // 삭제 API 호출
            }
        }

        binding.rvLibrary.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = pinnedAdapter
        }
    }


    // 좋아요한 음악 삭제 로직
    private fun removeLikedMusic(item: MusicListResponseDto) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.likeMusic(item.musicId) // API 호출
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "${item.name} 삭제 완료", Toast.LENGTH_SHORT).show()

                    likedMusicList.remove(item)         // 리스트에서 삭제
                    likedAdapter.notifyDataSetChanged() // RecyclerView 갱신
                } else {
                    Toast.makeText(requireContext(), "삭제 실패", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "삭제 실패: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 핀한 음악 삭제 로직
    private fun removePinnedMusic(item: MyRecordResponseDto) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.deleteRecord(item.recordId) // API 호출
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "${item.title} 삭제 완료", Toast.LENGTH_SHORT).show()

                    pinnedMusicList.remove(item)        // 리스트에서 제거
                    pinnedAdapter.notifyDataSetChanged() // RecyclerView 갱신
                } else {
                    Toast.makeText(requireContext(), "삭제 실패", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "삭제 실패: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }


    // 화면 종료
    // _binding을 null로 만들어 메모리 누수 방지
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}