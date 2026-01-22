package com.guru2.memody.onboarding

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R

class OnboardingRegionFragment : Fragment(R.layout.fragment_onboarding_region) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val regionSearchBox = view.findViewById<LinearLayout>(R.id.regionSearchBox)
        val etRegion = view.findViewById<EditText>(R.id.etRegion)
        val btnCurrent = view.findViewById<LinearLayout>(R.id.btnCurrentLocation)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        fun goSearch() {
            nav.navigate(R.id.action_region_to_search)
        }

        // 초기: 비활성
        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }

        // 검색박스(전체) 클릭 -> 검색 페이지로 이동
        regionSearchBox.setOnClickListener { goSearch() }

        etRegion.apply {
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
            setOnClickListener { goSearch() }
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) goSearch()
            }
        }

        //검색 화면에서 선택한 값 받아서 검색창에 표시
        nav.currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("selected_region")
            ?.observe(viewLifecycleOwner) { selected ->
                etRegion.setText(selected)
                setCtaEnabled(selected.isNotBlank())
            }

        // 현재 위치 기준 -> (나중에 GPS/API 연결) 지금은 UI 확인용 더미
        btnCurrent.setOnClickListener {
            val display = "서울특별시 마포구 연남동"
            etRegion.setText(display)
            setCtaEnabled(true)
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            nav.navigate(R.id.action_region_to_artist)
        }
    }
}
