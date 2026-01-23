package com.guru2.memody.onboarding

import android.Manifest
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.util.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class OnboardingRegionFragment : Fragment(R.layout.fragment_onboarding_region) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private lateinit var etRegion: EditText
    private lateinit var btnNext: TextView

    private val fused by lazy {
        LocationServices.getFusedLocationProviderClient(requireActivity())
    }

    private val requestLocationPerms =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
                    (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)

            if (granted) fetchCurrentRegion()
            // else: 권한 거부면 아무것도 안 함(유저가 검색으로 선택하게 두면 됨)
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val regionSearchBox = view.findViewById<LinearLayout>(R.id.regionSearchBox)
        etRegion = view.findViewById(R.id.etRegion)
        val btnCurrent = view.findViewById<LinearLayout>(R.id.btnCurrentLocation)
        btnNext = view.findViewById(R.id.btnNext)

        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        fun goSearch() {
            nav.navigate(R.id.action_region_to_search)
        }

        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }

        regionSearchBox.setOnClickListener { goSearch() }

        etRegion.apply {
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
            setOnClickListener { goSearch() }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) goSearch() }
        }

        // 검색 화면에서 선택한 지역 받기
        nav.currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("selected_region")
            ?.observe(viewLifecycleOwner) { selected ->
                etRegion.setText(selected)
                setCtaEnabled(selected.isNotBlank())
            }

        // 현재 위치 기준 (GPS)
        btnCurrent.setOnClickListener {
            requestLocationPerms.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        // 다음 -> PATCH /auth/region
        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            val regionFullName = etRegion.text?.toString().orEmpty().trim()
            if (regionFullName.isBlank()) return@setOnClickListener

            val userId = SessionStore.getUserId(requireContext()) ?: return@setOnClickListener

            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.instance.patchRegion(
                        region = regionFullName,
                        userId = userId
                    )

                    if (res.isSuccessful) {
                        nav.navigate(R.id.action_region_to_artist)
                    } else {
                        setCtaEnabled(true)
                    }
                } catch (e: Exception) {
                    setCtaEnabled(true)
                }
            }
        }
    }

    private fun fetchCurrentRegion() {
        // getCurrentLocation는 권한 있는 상태에서만 호출
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc == null) return@addOnSuccessListener

                lifecycleScope.launch {
                    val full = reverseGeocodeToRegion(loc.latitude, loc.longitude)
                    if (!full.isNullOrBlank()) {
                        etRegion.setText(full)
                        btnNext.isEnabled = true
                        btnNext.setBackgroundResource(bgEnabled)
                        btnNext.setTextColor(0xFFFFFFFF.toInt())
                    }
                }
            }
    }

    private suspend fun reverseGeocodeToRegion(lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(requireContext(), Locale.KOREA)
                val list = geocoder.getFromLocation(lat, lon, 1).orEmpty()
                val a = list.firstOrNull() ?: return@withContext null

                // “시/구/동” 만들기
                val sido = a.adminArea               // 서울특별시
                val sigungu = a.subAdminArea         // 마포구
                val dong = a.subLocality             // 연남동 (없으면 locality/thoroughfare로 fallback)
                    ?: a.locality
                    ?: a.thoroughfare

                listOfNotNull(sido, sigungu, dong)
                    .joinToString(" ")
                    .takeIf { it.isNotBlank() }
            } catch (e: Exception) {
                null
            }
        }
}
