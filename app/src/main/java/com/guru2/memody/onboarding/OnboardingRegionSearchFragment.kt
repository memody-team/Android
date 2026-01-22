package com.guru2.memody.onboarding

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R

class OnboardingRegionSearchFragment : Fragment(R.layout.fragment_onboarding_region_search) {

    data class Region(val sido: String, val sigungu: String, val dong: String) {
        val full: String get() = "$sido $sigungu $dong"
        val key: String get() = dong // 검색 대상: 동/읍/면
    }

    // TODO: 나중에 API 결과로 교체
    private val regions = listOf(
        Region("서울특별시", "마포구", "연남동"),
        Region("서울특별시", "마포구", "연희동"),
        Region("서울특별시", "서대문구", "연희동"),
        Region("서울특별시", "강남구", "역삼동"),
        Region("부산광역시", "해운대구", "우동"),
        Region("대구광역시", "수성구", "범어동"),
    )

    private lateinit var adapter: RegionAdapter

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


        adapter = RegionAdapter { selected ->
            nav.previousBackStackEntry
                ?.savedStateHandle
                ?.set("selected_region", selected.full)

            nav.popBackStack()
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        ivBack.setOnClickListener { nav.popBackStack() }
        ivClear.setOnClickListener { etQuery.setText("") }

        fun searchAndRender(q: String) {
            val query = q.trim()
            if (query.isEmpty()) {
                adapter.submit(emptyList())
                return
            }

            // 부분일치(초성검색 X)
            val filtered = regions.filter { it.key.contains(query) }

            // 정렬: 완전일치 > 접두일치 > 부분일치
            val sorted = filtered.sortedWith(
                compareBy<Region> {
                    when {
                        it.key == query -> 0
                        it.key.startsWith(query) -> 1
                        else -> 2
                    }
                }.thenBy { it.full }
            )

            // 최대 8개 노출
            adapter.submit(sorted.take(8))
        }

        etQuery.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchAndRender(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        adapter.submit(emptyList())
    }

    class RegionAdapter(private val onClick: (Region) -> Unit) :
        RecyclerView.Adapter<RegionVH>() {

        private val items = mutableListOf<Region>()

        fun submit(list: List<Region>) {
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

    class RegionVH(itemView: View, private val onClick: (Region) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val tv = itemView.findViewById<android.widget.TextView>(R.id.tvRegion)
        private var current: Region? = null

        init {
            itemView.setOnClickListener { current?.let(onClick) }
        }

        fun bind(item: Region) {
            current = item
            tv.text = item.full
        }



    }

}
