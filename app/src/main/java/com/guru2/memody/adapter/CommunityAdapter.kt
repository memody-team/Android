package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemCommunityUserBinding
import com.guru2.memody.model.CommunityDto // 혹은 CommunityGroupingDto (백엔드랑 맞춘 이름)

class CommunityAdapter(private val userList: List<CommunityDto>) :
    RecyclerView.Adapter<CommunityAdapter.UserViewHolder>() {

    inner class UserViewHolder(val binding: ItemCommunityUserBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: CommunityDto) {
            // 1. 닉네임 null 처리 (앱 죽는 원인 해결)
            // user.username이 null이면 "알 수 없음"을 넣음
            val safeNickname = user.nickname ?: "알 수 없음"

            // 2. 텍스트 설정
            binding.tvNickname.text = safeNickname

            // 3. 프로필 이니셜 (비어있으면 ? 표시)
            binding.tvProfileInitial.text = if (safeNickname.isNotEmpty()) {
                safeNickname.first().toString()
            } else {
                "?"
            }

            // 4. 리사이클러뷰 연결 (가로 스크롤)
            // records가 null일 수도 있으니 안전하게 빈 리스트 처리
            val safeRecords = user.records ?: emptyList()

            val recordAdapter = UserRecordAdapter(safeRecords)

            binding.rvUserRecords.apply {
                adapter = recordAdapter
                // ★ 가로 스크롤 필수 설정
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                setRecycledViewPool(RecyclerView.RecycledViewPool()) // 성능 최적화
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemCommunityUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(userList[position])
    }

    override fun getItemCount(): Int = userList.size
}