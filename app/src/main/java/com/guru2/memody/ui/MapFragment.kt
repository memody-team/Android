package com.guru2.memody.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentMapBinding
import com.guru2.memody.model.RecordPinResponseDto
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.record.MusicSearchActivity
import com.guru2.memody.util.BitmapUtil // 작성한 유틸 import 필수
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var googleMap: GoogleMap

    private val LOCATION_PERMISSION_REQUEST = 1001

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    // 현재 모드 (내 핀 / 다른 유저 핀)
    private var currentMode: Mode = Mode.MY
    enum class Mode { MY, OTHER }

    private var markerLoadingJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMapBinding.bind(view)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        // 지도 객체 가져오기
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // 1. 내 핀 버튼 리스너
        binding.btnMyPin.setOnClickListener {
            if (currentMode != Mode.MY) {
                currentMode = Mode.MY
                updateTabStyle(isMyPin = true)
                fetchAndShowPins()
            }
        }

        // 2. 다른 유저 핀 버튼 리스너
        binding.btnOtherPin.setOnClickListener {
            if (currentMode != Mode.OTHER) {
                currentMode = Mode.OTHER
                updateTabStyle(isMyPin = false)
                fetchAndShowPins()
            }
        }

        // 3. 내 위치로 이동 버튼
        binding.btnMyLocation.setOnClickListener {
            if (hasLocationPermission()) {
                moveToMyLocation()
            } else {
                requestLocationPermission()
            }
        }

        // 4. 핀 추가 버튼 (글쓰기 화면 이동)
        binding.fabAddPin.setOnClickListener {
            getCurrentLocationAndThen {
                startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
            }
        }

        applyModeUI()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // ★ 지도 스타일 적용 (다크 모드)
        try {
            val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_dark)
            )
            if (!success) Log.e("MapStyle", "Style parsing failed.")
        } catch (e: Resources.NotFoundException) {
            Log.e("MapStyle", "Can't find style. Error: ", e)
        }

        googleMap.uiSettings.isMyLocationButtonEnabled = false

        if (hasLocationPermission()) {
            googleMap.isMyLocationEnabled = true
            moveToMyLocation()
        } else {
            requestLocationPermission()
        }

        // 지도 빈 곳 클릭 시 오버레이 숨기기 (내 핀 모드일 때만)
        googleMap.setOnMapClickListener {
            if (currentMode == Mode.MY) {
                binding.pinOverlay.root.visibility = View.GONE
            }
        }

        // 마커 클릭 리스너
        googleMap.setOnMarkerClickListener { marker ->
            val pin = marker.tag as? RecordPinResponseDto ?: return@setOnMarkerClickListener false

            if (currentMode == Mode.MY) {
                // 내 핀이면 상세 오버레이 띄우기 (구현 필요 시 추가)
                // showPinOverlay(pin)
                true
            } else {
                // 다른 유저 핀이면 바텀시트 띄우기
                // OtherPinDetailBottomSheetFragment.newInstance(pin.recordId).show(...)
                true
            }
        }

        // 지도 준비되면 데이터 로딩 시작
        fetchAndShowPins()
    }

    // 핀 데이터 가져와서 보여주기 (통합 함수)
    private fun fetchAndShowPins() {
        googleMap.clear() // 기존 마커 삭제

        lifecycleScope.launch {
            try {
                val pinList = if (currentMode == Mode.MY) {
                    getMyPins()
                } else {
                    getOtherUserPins()
                }

                if (!pinList.isNullOrEmpty()) {
                    Log.d("MapSuccess", "${currentMode} 핀 개수: ${pinList.size}")
                    addMarkersToMap(pinList)
                } else {
                    Toast.makeText(requireContext(), "표시할 핀이 없습니다.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("MapError", "데이터 로드 실패", e)
            }
        }
    }

    // 내 핀 API 호출
    private suspend fun getMyPins(): List<RecordPinResponseDto>? {
        return try {
            val response = RetrofitClient.instance.getMyMap()
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            Log.e("MapError", "MyPins Network fail", e)
            null
        }
    }

    // 다른 유저 핀 API 호출
    private suspend fun getOtherUserPins(): List<RecordPinResponseDto>? {
        return try {
            val response = RetrofitClient.instance.getOtherMap()
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            Log.e("MapError", "OtherPins Network fail", e)
            null
        }
    }

    // 지도에 커스텀 마커 찍기 (BitmapUtil 사용)
    private fun addMarkersToMap(pinList: List<RecordPinResponseDto>) {
        markerLoadingJob?.cancel()

        markerLoadingJob = lifecycleScope.launch {
            val deferredMarkers = pinList.map { pin ->
                async {
                    // BitmapUtil을 통해 커스텀 마커 비트맵 생성
                    val bitmap = BitmapUtil.createBitmapFromView(requireContext(), pin.thumbnailUrl)
                    Pair(pin, bitmap)
                }
            }

            val loadedMarkers = deferredMarkers.awaitAll()

            loadedMarkers.forEach { (pin, bitmap) ->
                val marker = googleMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(pin.latitude, pin.longitude))
                        .title(pin.recordId.toString()) // 혹은 pin.musicName
                        .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
                )
                marker?.tag = pin
            }
        }
    }

    private fun updateTabStyle(isMyPin: Boolean) {
        if (isMyPin) {
            binding.btnMyPin.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.btnMyPin.setTextColor(Color.WHITE)
            binding.btnOtherPin.setBackgroundResource(R.drawable.bg_tab_unselected)
            binding.btnOtherPin.setTextColor(Color.parseColor("#8E8E93"))
        } else {
            binding.btnOtherPin.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.btnOtherPin.setTextColor(Color.WHITE)
            binding.btnMyPin.setBackgroundResource(R.drawable.bg_tab_unselected)
            binding.btnMyPin.setTextColor(Color.parseColor("#8E8E93"))
        }
        applyModeUI()
    }

    private fun applyModeUI() {
        if (currentMode == Mode.MY) {
            binding.btnMyLocation.visibility = View.VISIBLE
            binding.fabAddPin.visibility = View.VISIBLE
        } else {
            binding.btnMyLocation.visibility = View.GONE
            binding.fabAddPin.visibility = View.GONE
        }

    }

    private fun moveToMyLocation() {
        if (!hasLocationPermission()) return
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val myLatLng = LatLng(it.latitude, it.longitude)
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLatLng, 16f))
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            googleMap.isMyLocationEnabled = true
            moveToMyLocation()
        }
    }

    private fun getCurrentLocationAndThen(onDone: () -> Unit) {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}