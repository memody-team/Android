package com.guru2.memody.onboarding

import android.Manifest
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.guru2.memody.R
import com.guru2.memody.model.PatchRegionRequest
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

    // 현재 위치 선택 시에만 좌표 저장
    private var selectedLat: Double? = null
    private var selectedLon: Double? = null

    private val fused by lazy {
        LocationServices.getFusedLocationProviderClient(requireActivity())
    }

    private val requestLocationPerms =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted =
                (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
                        (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)

            if (granted) fetchCurrentRegion()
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

        // 검색 화면에서 선택한 지역 받기 (서버 기준 포맷)
        nav.currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("selected_region")
            ?.observe(viewLifecycleOwner) { selected ->
                etRegion.setText(selected)

                // 검색으로 선택한 경우 좌표는 모름 → null
                selectedLat = null
                selectedLon = null

                setCtaEnabled(selected.isNotBlank())
            }

        // 현재 위치 기준
        btnCurrent.setOnClickListener {
            requestLocationPerms.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        // 다음 → PATCH /auth/region
        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            val regionFullName = etRegion.text?.toString().orEmpty().trim()
            if (regionFullName.isBlank()) return@setOnClickListener

            // 도/시/구 필수 정책 강제
            if (!hasDoSiGu(regionFullName)) {
                Toast.makeText(
                    requireContext(),
                    "도/시/구가 모두 포함된 지역을 선택해 주세요.",
                    Toast.LENGTH_SHORT
                ).show()
                goSearch()
                return@setOnClickListener
            }

            val userId = SessionStore.getUserId(requireContext()) ?: run {
                Toast.makeText(
                    requireContext(),
                    "사용자 정보가 없어요. 다시 로그인해 주세요.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    val body = PatchRegionRequest(
                        region = regionFullName,
                        latitude = selectedLat,
                        longitude = selectedLon
                    )

                    val res = RetrofitClient.instance.patchRegion(
                        userId = userId,
                        body = body
                    )

                    if (res.isSuccessful) {
                        nav.navigate(R.id.action_region_to_artist)
                    } else {
                        when (res.code()) {
                            404 -> Toast.makeText(
                                requireContext(),
                                "지역을 찾을 수 없어요. 검색으로 다시 선택해 주세요.",
                                Toast.LENGTH_SHORT
                            ).show()
                            409 -> Toast.makeText(
                                requireContext(),
                                "이미 존재하는 사용자예요.",
                                Toast.LENGTH_SHORT
                            ).show()
                            else -> Toast.makeText(
                                requireContext(),
                                "지역 설정에 실패했어요.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        setCtaEnabled(true)
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "네트워크 오류가 발생했어요.",
                        Toast.LENGTH_SHORT
                    ).show()
                    setCtaEnabled(true)
                }
            }
        }
    }

    // 현재 위치 → 역지오코딩
    private fun fetchCurrentRegion() {
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc == null) return@addOnSuccessListener

                selectedLat = loc.latitude
                selectedLon = loc.longitude

                lifecycleScope.launch {
                    val full = reverseGeocodeToRegion(loc.latitude, loc.longitude)
                    if (full.isNullOrBlank()) {
                        Toast.makeText(
                            requireContext(),
                            "현재 위치를 확인할 수 없어요.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    etRegion.setText(full)
                    btnNext.isEnabled = true
                    btnNext.setBackgroundResource(bgEnabled)
                    btnNext.setTextColor(0xFFFFFFFF.toInt())

                    // 도/시/구 안 맞으면 검색으로 유도
                    if (!hasDoSiGu(full)) {
                        Toast.makeText(
                            requireContext(),
                            "정확한 지역을 위해 검색으로 선택해 주세요.",
                            Toast.LENGTH_SHORT
                        ).show()
                        (parentFragment as NavHostFragment)
                            .navController
                            .navigate(R.id.action_region_to_search)
                    }
                }
            }
    }

    // 도 / 시 / 구 필수 검증
    private fun hasDoSiGu(region: String): Boolean {
        val r = region.trim()

        val hasDoOrMetro =
            r.contains("도") || r.contains("특별시") || r.contains("광역시")
        val hasSi = r.contains("시")
        val hasGu = r.contains("구")

        val isSejong = r.contains("세종특별자치시")

        return if (isSejong) {
            hasDoOrMetro
        } else {
            hasDoOrMetro && hasSi && hasGu
        }
    }

    private suspend fun reverseGeocodeToRegion(lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(requireContext(), Locale.KOREA)
                val list = geocoder.getFromLocation(lat, lon, 1).orEmpty()
                val a = list.firstOrNull() ?: return@withContext null

                val province = a.adminArea           // 경기도
                val city = a.locality                // 성남시
                    ?: a.subAdminArea
                val district = a.subLocality         // 분당구
                    ?: a.subAdminArea
                val dong = a.thoroughfare
                    ?: a.subLocality
                    ?: a.featureName

                listOfNotNull(province, city, district, dong)
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(" ")
                    .takeIf { it.isNotBlank() }
            } catch (e: Exception) {
                null
            }
        }
}
