package com.guru2.memody.onboarding

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OnboardingRegionSearchFragment : Fragment(R.layout.fragment_onboarding_region_search) {

    private lateinit var adapter: RegionAdapter
    private var searchJob: Job? = null

    // 온보딩 흐름(중첩 NavHost)에서도, 단독 화면에서도 동일하게 동작시키기 위한 분기
    private fun onboardingNav() =
        (parentFragment as? NavHostFragment)?.navController ?: findNavController()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = onboardingNav()

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val etQuery = view.findViewById<EditText>(R.id.etQuery)
        val ivClear = view.findViewById<ImageView>(R.id.ivClear)

        val rv = view.findViewById<RecyclerView>(R.id.rv)
        rv.addItemDecoration(
            SpacingDecoration(resources.getDimensionPixelSize(R.dimen.space_16))
        )

        adapter = RegionAdapter { selectedFullName ->
            // 검색 화면은 결과만 반환, 적용/검증은 이전 화면에서 처리
            nav.previousBackStackEntry
                ?.savedStateHandle
                ?.set("selected_region", selectedFullName)

            nav.popBackStack()
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        fun runSearch(queryRaw: String) {
            val q = queryRaw.trim()

            // 빈 입력은 서버 호출 없이 결과만 초기화
            if (q.isEmpty()) {
                searchJob?.cancel()
                adapter.submit(emptyList())
                return
            }

            // 빠른 입력 중에는 마지막 요청만 유효하게 유지
            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(300)

                try {
                    val res = RetrofitClient.instance.searchRegion(q)

                    if (res.isSuccessful) {
                        // 검색 결과는 서버 반환값을 그대로 노출
                        adapter.submit(res.body().orEmpty())
                    } else {
                        adapter.submit(emptyList())
                    }

                } catch (e: Exception) {
                    // 검색 실패 시 빈 상태로 유지
                    adapter.submit(emptyList())
                }
            }
        }

        ivBack.setOnClickListener { nav.popBackStack() }
        ivClear.setOnClickListener { etQuery.setText("") }

        // 검색 트리거는 runSearch로만 통일
        etQuery.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                runSearch(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 초기 진입 시 빈 리스트 상태
        adapter.submit(emptyList())
    }

    class RegionAdapter(private val onClick: (String) -> Unit) :
        RecyclerView.Adapter<RegionVH>() {

        private val items = mutableListOf<String>()

        fun submit(list: List<String>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RegionVH {
            val v = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_region, parent, false)
            return RegionVH(v, onClick)
        }

        override fun onBindViewHolder(holder: RegionVH, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size
    }

    class RegionVH(itemView: View, private val onClick: (String) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val tv = itemView.findViewById<android.widget.TextView>(R.id.tvRegion)
        private var current: String? = null

        init {
            itemView.setOnClickListener { current?.let(onClick) }
        }

        fun bind(fullName: String) {
            current = fullName
            tv.text = fullName
        }
    }
}
