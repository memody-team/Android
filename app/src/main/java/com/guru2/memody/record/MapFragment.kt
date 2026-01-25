package com.guru2.memody.record

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.guru2.memody.R
import com.guru2.memody.databinding.FragmentMapBinding
import com.guru2.memody.model.RecordDetailDto
import com.guru2.memody.model.RecordPinResponseDto
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.util.BitmapUtil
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
    private lateinit var actionIcon: ImageView


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMapBinding.bind(view)

        actionIcon = binding.pinOverlay.ivActionIcon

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
                resetMapState()
                actionIcon.setImageResource(android.R.drawable.ic_menu_delete)
                actionIcon.setColorFilter(Color.parseColor("#BDBDBD")) // 회색
            }
        }

        // 2. 다른 유저 핀 버튼 리스너
        binding.btnOtherPin.setOnClickListener {
            if (currentMode != Mode.OTHER) {
                currentMode = Mode.OTHER
                updateTabStyle(isMyPin = false)
                fetchAndShowPins()
                resetMapState()
                actionIcon.setImageResource(R.drawable.ic_emotion)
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
                getCurrentLocationAndThen {
                    startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
                }
            } else {

                binding.fabAddPin.visibility = View.GONE
                parentFragmentManager.beginTransaction()
                    .replace(R.id.rootMap, CommunityFragment())
                    .addToBackStack(null) // 뒤로가기 누르면 지도 화면으로
                    .commit()
            }
        }

        applyModeUI()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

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

        googleMap.setOnMarkerClickListener { clickedMarker ->
            val pinSimpleData = clickedMarker.tag as? RecordPinResponseDto
                ?: return@setOnMarkerClickListener false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.getMapDetail(pinSimpleData.recordId)

                    if (_binding == null) return@launch

                    if (response.isSuccessful && response.body() != null) {
                        val detailData = response.body()!!
                        handleMarkerClick(clickedMarker, detailData)
                    } else {
                        Toast.makeText(requireContext(), "상세 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Log.e("MapClick", "API 호출 실패", e)
                    // ★★★ [수정 1-1] 여기도 체크 (Context가 필요하므로)
                    if (context != null) {
                        Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            true
        }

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
            LatLng(
                clickedMarker.position.latitude - 0.002,
                clickedMarker.position.longitude
            ) // 위도 살짝 조정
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
                    }
                }
            }
        }
        selectedMarker = null
    }

    private fun fetchAndShowPins() {
        googleMap.clear()

        lifecycleScope.launch {
            try {
                val pinList = if (currentMode == Mode.MY) {
                    getMyPins()
                } else {
                    getOtherUserPins()
                }

                // ★★★ [수정 2] 뷰가 살아있는지 체크
                if (_binding == null) return@launch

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

        // 이미지 컨테이너 초기화
        val container = binding.pinOverlay.imageContainer
        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }

        // 이미지 로드 로직
        val hasThumbnail = !detail.thumbnail.isNullOrBlank()
        val hasImages = !detail.imageUrls.isNullOrEmpty()

        if (hasThumbnail || hasImages) {
            binding.pinOverlay.scrollImages.visibility = View.VISIBLE
            // 패딩 조절 코드 삭제함 (XML에서 처리)

            // A. 앨범 아트
            if (hasThumbnail) {
                binding.pinOverlay.ivAlbumArt.visibility = View.VISIBLE
                Glide.with(this).load(detail.thumbnail).centerCrop().into(binding.pinOverlay.ivAlbumArt)
            } else {
                binding.pinOverlay.ivAlbumArt.visibility = View.GONE
            }

            // B. 추가 이미지
            detail.imageUrls?.forEach { relativePath ->
                val view = layoutInflater.inflate(R.layout.item_overlay_image, container, false)
                val iv = view.findViewById<ImageView>(R.id.ivImage)

                // URL 처리
                val fullUrl = if (relativePath.startsWith("http")) relativePath
                else "${RetrofitClient.BASE_URL}${relativePath.removePrefix("/")}"

                Glide.with(this).load(fullUrl).centerCrop()
                    .placeholder(R.color.gray_light).error(R.color.gray_light).into(iv)
                container.addView(view)
            }

            // 첫 번째 카드(앨범아트) visibility 처리
            val firstCard = container.getChildAt(0)
            firstCard.visibility = if(hasThumbnail) View.VISIBLE else View.GONE

        } else {
            binding.pinOverlay.scrollImages.visibility = View.GONE
        }

        // 뮤직 앱 버튼 리스너
        binding.pinOverlay.btnSpotify.setOnClickListener {
            Toast.makeText(requireContext(), "스포티파이로 이동합니다.", Toast.LENGTH_SHORT).show()
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(detail.spotifyUrl))
            startActivity(intent)
        }
        binding.pinOverlay.btnAppleMusic.setOnClickListener {
            Toast.makeText(requireContext(), "애플 뮤직으로 이동합니다.", Toast.LENGTH_SHORT).show()
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(detail.itunesUrl))
            startActivity(intent)
        }

        val actionBtn = binding.pinOverlay.btnDelete
        val actionIcon = binding.pinOverlay.ivActionIcon

        actionBtn.setOnClickListener(null)

        if (currentMode == Mode.MY) {
            actionIcon.setImageResource(android.R.drawable.ic_menu_delete)
            actionIcon.setColorFilter(Color.parseColor("#BDBDBD"))
            actionBtn.setBackgroundResource(R.drawable.bg_btn_circle) // 기본 배경

            actionBtn.setOnClickListener {
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.deleteRecord(detail.recordId)

                        // ★★★ 체크!
                        if (_binding == null) return@launch

                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "기록 삭제 완료", Toast.LENGTH_SHORT).show()
                            resetMapState()
                            fetchAndShowPins()
                        } else {
                            Toast.makeText(requireContext(), "삭제 실패", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        if (context != null) Toast.makeText(requireContext(), "오류 발생", Toast.LENGTH_SHORT).show()
                    }
                }
            }

        } else {
            actionIcon.setImageResource(R.drawable.ic_emotion)

            fun updateLikeUI(isLiked: Boolean) {
                if (_binding == null || context == null) return

                if (isLiked) {
                    actionBtn.setBackgroundResource(R.drawable.bg_btn_circle_pink)
                    actionIcon.setColorFilter(Color.WHITE)
                } else {
                    actionBtn.setBackgroundResource(R.drawable.bg_btn_circle)
                    actionIcon.setColorFilter(Color.WHITE)
                }
            }
            updateLikeUI(detail.liked)

            actionBtn.setOnClickListener {
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.likeRecord(detail.recordId)

                        // ★★★ 체크!
                        if (_binding == null) return@launch

                        if (response.isSuccessful) {
                            val likeData = response.body()
                            if (likeData != null) {
                                updateLikeUI(likeData.like)
                                if (likeData.like) Toast.makeText(requireContext(), "좋아요! ❤️", Toast.LENGTH_SHORT).show()
                                else Toast.makeText(requireContext(), "좋아요 취소", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        if (context != null) Toast.makeText(requireContext(), "다시 시도해주세요.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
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