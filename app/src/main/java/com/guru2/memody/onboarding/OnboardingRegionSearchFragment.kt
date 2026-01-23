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
            nav.previousBackStackEntry
                ?.savedStateHandle
                ?.set("selected_region", selectedFullName)

            nav.popBackStack()
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        fun runSearch(queryRaw: String) {
            val q = queryRaw.trim()

            if (q.isEmpty()) {
                searchJob?.cancel()
                adapter.submit(emptyList())
                return
            }

            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(300)

                try {
                    val res = RetrofitClient.instance.searchRegion(q)

                    if (res.isSuccessful) {
                        val list = res.body().orEmpty()
                        adapter.submit(list)
                    } else {
                        adapter.submit(emptyList())
                    }

                } catch (e: Exception) {
                    adapter.submit(emptyList())
                }
            }
        }

        ivBack.setOnClickListener { nav.popBackStack() }
        ivClear.setOnClickListener { etQuery.setText("") }

        etQuery.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                runSearch(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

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
