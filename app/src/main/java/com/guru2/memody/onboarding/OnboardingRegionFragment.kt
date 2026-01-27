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

    // 검색 선택은 좌표 없이 지역명만, 현재 위치 선택은 좌표까지 함께 전송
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

            // 권한 승인된 경우에만 현재 위치 흐름으로 진입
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

        // 지역 확정 전에는 진행 불가
        setCtaEnabled(false)

        ivBack.setOnClickListener { nav.popBackStack() }
        regionSearchBox.setOnClickListener { goSearch() }

        // 지역 입력은 직접 타이핑하지 않고, 검색/현재위치로만 들어오게 고정
        etRegion.apply {
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
            setOnClickListener { goSearch() }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) goSearch() }
        }

        // 검색에서 선택된 값은 지역명만 사용(좌표는 비움)
        nav.currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("selected_region")
            ?.observe(viewLifecycleOwner) { selected ->
                etRegion.setText(selected)

                selectedLat = null
                selectedLon = null

                setCtaEnabled(selected.isNotBlank())
            }

        // 현재 위치는 권한 승인 후 역지오코딩으로 지역명을 채움
        btnCurrent.setOnClickListener {
            requestLocationPerms.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            val regionFullName = etRegion.text?.toString().orEmpty().trim()
            if (regionFullName.isBlank()) return@setOnClickListener

            // 서버/추천 기준으로 도/시/구 형태를 강제(세종 예외)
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

            // 요청 중 중복 탭 방지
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
                        // 서버 응답 코드는 사용자 안내 문구만 분기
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

    private fun fetchCurrentRegion() {
        // 현재 위치 선택은 좌표를 함께 저장해서 서버에 그대로 전달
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

                    // 현재 위치 결과가 정책을 못 맞추면 검색에서 확정하도록 유도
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

    // 도/시/구 정책 검증(세종은 예외)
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

                // 서버에 보내는 지역 문자열은 "도/광역시 + 시/구 + 동" 형태로 최대한 맞춤
                val province = a.adminArea
                val city = a.locality ?: a.subAdminArea
                val district = a.subLocality ?: a.subAdminArea
                val dong = a.thoroughfare ?: a.subLocality ?: a.featureName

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
