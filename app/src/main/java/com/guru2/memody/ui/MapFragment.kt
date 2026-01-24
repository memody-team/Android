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
import androidx.transition.Visibility
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentMapBinding
import com.guru2.memody.model.RecordDetailDto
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
    private val activeMarkers = mutableListOf<Marker>()
    private var selectedMarker: Marker? = null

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

        binding.fabAddPin.setOnClickListener {
            if (currentMode == Mode.MY) {
                // [내 핀 모드] -> 글쓰기 화면으로 이동 (기존 로직)
                getCurrentLocationAndThen {
                    startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
                }
            } else {
                // [다른 유저 모드] -> 햄버거 버튼 클릭 동작 (예: 필터/메뉴 열기)
                // 여기에 원하는 동작을 구현하세요. 일단 토스트 메시지 띄움.
                Toast.makeText(requireContext(), "필터 메뉴를 엽니다.", Toast.LENGTH_SHORT).show()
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

        googleMap.setOnMapClickListener {
            resetMapState()
        }

        // ★ 3. 마커 클릭 리스너
        googleMap.setOnMarkerClickListener { clickedMarker ->
            val pinSimpleData = clickedMarker.tag as? RecordPinResponseDto
                ?: return@setOnMarkerClickListener false

            // 2. 코루틴을 열어서 API 호출 (비동기 처리)
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.getMapDetail(pinSimpleData.recordId)

                    if (response.isSuccessful && response.body() != null) {
                        val detailData = response.body()!!


                        handleMarkerClick(clickedMarker, detailData) // 상세 데이터 전달

                    } else {
                        Toast.makeText(requireContext(), "상세 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Log.e("MapClick", "API 호출 실패", e)
                    Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                } finally {
                    // (선택) 로딩 표시 끝
                }
            }

            true // true를 반환하면 지도 카메라가 기본 동작(가운데 정렬)을 하지 않음 (커스텀 이동 하려면 true)
        }

        // 지도 준비되면 데이터 로딩 시작
        fetchAndShowPins()
    }

    // ★ 마커 클릭 시 처리 로직
    private fun handleMarkerClick(clickedMarker: Marker, pinData: RecordDetailDto) {

        binding.fabAddPin.visibility = View.GONE
        selectedMarker?.let { prevMarker ->
            if (prevMarker != clickedMarker) {
                lifecycleScope.launch {
                    val originalBitmap = BitmapUtil.createBitmapFromView(requireContext(), (prevMarker.tag as RecordPinResponseDto).thumbnailUrl, isSelected = false)
                    prevMarker.setIcon(BitmapDescriptorFactory.fromBitmap(originalBitmap))
                }
            }
        }
        selectedMarker = clickedMarker

        // 2. 클릭된 마커를 크게 만듦 (비동기 처리)
        lifecycleScope.launch {
            val bigBitmap = BitmapUtil.createBitmapFromView(requireContext(), pinData.thumbnail, isSelected = true)
            clickedMarker.setIcon(BitmapDescriptorFactory.fromBitmap(bigBitmap))
            // 마커를 맨 앞으로 가져옴
            clickedMarker.zIndex = 1.0f
        }

        // 3. 나머지 마커 숨기기
        activeMarkers.forEach { marker ->
            marker.isVisible = (marker == clickedMarker)
        }

        // 4. 지도 카메라를 살짝 이동 (마커가 바텀시트에 가려지지 않게 위로)
        val cameraUpdate = CameraUpdateFactory.newLatLng(
            LatLng(clickedMarker.position.latitude - 0.002, clickedMarker.position.longitude) // 위도 살짝 조정
        )
        googleMap.animateCamera(cameraUpdate)

        // 5. 바텀시트(오버레이) 데이터 채우고 보이기
        showPinOverlay(pinData)
    }

    // ★ 지도 상태 초기화 (모든 핀 보이기 + 크기 복구)
    private fun resetMapState() {
        binding.fabAddPin.visibility = View.VISIBLE
        binding.pinOverlay.root.visibility = View.GONE

        // 모든 마커 다시 보이기
        activeMarkers.forEach { it.isVisible = true }

        // 선택된 마커가 있었다면 원래 크기로 복구
        selectedMarker?.let { marker ->
            val data = marker.tag as? RecordPinResponseDto
            if (data != null) {
                lifecycleScope.launch {
                    val originalBitmap = BitmapUtil.createBitmapFromView(requireContext(), data.thumbnailUrl, isSelected = false)
                    try {
                        marker.setIcon(BitmapDescriptorFactory.fromBitmap(originalBitmap))
                        marker.zIndex = 0.0f
                    } catch (e: Exception) {
                        // 마커가 이미 제거되었을 경우 무시
                    }
                }
            }
        }
        selectedMarker = null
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

    private fun showPinOverlay(detail: RecordDetailDto) {
        binding.pinOverlay.root.visibility = View.VISIBLE

        // 텍스트 데이터 설정
        binding.pinOverlay.tvSongTitle.text = detail.title
        binding.pinOverlay.tvArtist.text = detail.artist
        binding.pinOverlay.tvContent.text = detail.content
        binding.pinOverlay.tvDate.text = detail.recordDate

        // ★ [핵심] 사진이 있으면 보여주고, 없으면 아예 숨김 (회색 네모 방지)
        if (!detail.thumbnail.isNullOrBlank()) {
            binding.pinOverlay.scrollImages.visibility = View.VISIBLE

            // 패딩 복구 (사진 있을 때 텍스트 위치)
            binding.pinOverlay.contentContainer.setPadding(0, dpToPx(50), 0, dpToPx(40))

            Glide.with(this)
                .load(detail.thumbnail)
                .centerCrop()
                .into(binding.pinOverlay.ivAlbumArt)

            // (서브 이미지가 있다면 로드, 없으면 GONE 처리 등 추가 가능)

        } else {
            // 사진 없음 -> 스크롤뷰 숨김!
            binding.pinOverlay.scrollImages.visibility = View.GONE

            // 사진이 없으니 텍스트 위쪽 여백을 줄여서 자연스럽게 만듦
            binding.pinOverlay.contentContainer.setPadding(0, dpToPx(24), 0, dpToPx(40))
        }
        // 버튼 리스너 (기능 구현은 나중에)
        binding.pinOverlay.btnSpotify.setOnClickListener {
            Toast.makeText(requireContext(), "스포티파이 연결", Toast.LENGTH_SHORT).show()
        }

        binding.pinOverlay.btnAppleMusic.setOnClickListener {
            Toast.makeText(requireContext(), "애플뮤직 연결", Toast.LENGTH_SHORT).show()
        }

        binding.pinOverlay.btnDelete.setOnClickListener {
            Toast.makeText(requireContext(), "기록 삭제 기능", Toast.LENGTH_SHORT).show()
        }
    }

    // 핀 찍기 함수 수정
    private fun addMarkersToMap(pinList: List<RecordPinResponseDto>) {
        markerLoadingJob?.cancel()

        // 기존 관리 리스트 비우기
        activeMarkers.clear()

        markerLoadingJob = lifecycleScope.launch {
            val deferredMarkers = pinList.map { pin ->
                async {
                    // 기본 상태는 isSelected = false
                    val bitmap = BitmapUtil.createBitmapFromView(requireContext(), pin.thumbnailUrl, isSelected = false)
                    Pair(pin, bitmap)
                }
            }

            val loadedMarkers = deferredMarkers.awaitAll()

            loadedMarkers.forEach { (pin, bitmap) ->
                val marker = googleMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(pin.latitude, pin.longitude))
                        .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
                        .title(pin.recordId.toString())
                )
                marker?.tag = pin

                // ★ 리스트에 추가 (나중에 숨기거나 찾을 때 씀)
                marker?.let { activeMarkers.add(it) }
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
        // 1. 두 모드 다 버튼은 무조건 보임
        binding.btnMyLocation.visibility = View.VISIBLE
        binding.fabAddPin.visibility = View.VISIBLE

        // 2. 오버레이는 모드에 따라 숨김/보임 (기존 로직 유지)
        if (currentMode == Mode.MY) {
            // [내 핀 모드] -> 아이콘을 '플러스(+)'로 설정
            binding.fabAddPin.setImageResource(android.R.drawable.ic_input_add)

            // 내 핀 오버레이는 지도 클릭 시 처리하므로 여기선 건드리지 않음
        } else {
            // [다른 유저 모드] -> 아이콘을 '햄버거(≡)'로 설정
            binding.fabAddPin.setImageResource(R.drawable.ic_hamburger)

            // 내 핀 오버레이가 떠있다면 숨김
            binding.pinOverlay.root.visibility = View.GONE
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

    // dp -> px 변환 함수 (MapFragment 안에 추가)
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}