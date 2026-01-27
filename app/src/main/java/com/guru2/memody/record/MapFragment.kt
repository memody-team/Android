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
    // 현재 내 위치를 받아오기 위한 FusedLocationProviderClient, 구글맵 객체 선언
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var googleMap: GoogleMap

    // 위치 허용 요청 코드
    private val LOCATION_PERMISSION_REQUEST = 1001

    // 현재 보기 모드 확인 (MY = 내 핀, OTHER = 다른 유저 핀)
    private var currentMode: Mode = Mode.MY
    enum class Mode { MY, OTHER }

    // 맵 프레그먼트가 들어갈 바인딩 변수 선언
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    // 마커 관리
    private var markerLoadingJob: Job? = null
    private val activeMarkers = mutableListOf<Marker>()
    private var selectedMarker: Marker? = null
    private lateinit var actionIcon: ImageView


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMapBinding.bind(view)

        // 초기화
        actionIcon = binding.pinOverlay.ivActionIcon
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        // 구글 맵 프래그먼트 로딩 (비동기)
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // 내 핀 보기 버튼 클릭 시 초기 설정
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

        // 다른 유저 핀 보기 클릭 시 초기 설정
        binding.btnOtherPin.setOnClickListener {
            if (currentMode != Mode.OTHER) {
                currentMode = Mode.OTHER
                updateTabStyle(isMyPin = false)
                fetchAndShowPins()
                resetMapState()
                actionIcon.setImageResource(R.drawable.ic_emotion)
            }
        }

        // 내 위치 버튼 클릭 리스너(우측 하단 검은 버튼)
        binding.btnMyLocation.setOnClickListener {
            if (hasLocationPermission()) {
                moveToMyLocation()
            } else {
                requestLocationPermission()
            }
        }

        // 메인 액션 버튼 리스너(우측 하단 핑크 버튼)
        binding.fabAddPin.setOnClickListener {
            // 내 핀 보기 상태일 때
            if (currentMode == Mode.MY) {
                // 현재 위치 확인 후 음악 기록 액티비티로 이동
                getCurrentLocationAndThen {
                    startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
                }
            }
            // 다른 유저 핀 보기 상태일 때
            else {
                // 햄버거 버튼 숨기기
                binding.fabAddPin.visibility = View.GONE
                parentFragmentManager.beginTransaction()
                    //커뮤니티 프레그먼트로 전환
                    .replace(R.id.rootMap, CommunityFragment())
                    .addToBackStack(null) // 뒤로가기 누르면 지도 화면으로
                    .commit()
            }
        }
        // 현재 모드에 따라 UI 적용
        applyModeUI()
    }

    // 구글 맵 로딩이 완료되었을 때 호출되는 콜백 함수
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        try {
            // 지도에 UI와 어울리는 다크 모드 스타일 적용
            val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_dark)
            )
            // 테마 적용 실패 시 로그
            if (!success) Log.e("MapStyle", "Style parsing failed.")
        } catch (e: Resources.NotFoundException) {
            Log.e("MapStyle", "Can't find style. Error: ", e)
        }

        // 내 위치 버튼 숨기기(커스텀 버튼 사용을 위해)
        googleMap.uiSettings.isMyLocationButtonEnabled = false

        // 위치 권한 체크 및 초기 이동
        if (hasLocationPermission()) {
            googleMap.isMyLocationEnabled = true
            moveToMyLocation()
        }
        else {
            // 권한 요청
            requestLocationPermission()
        }

        // 지도 바탕을 누를 경우, 선택된 핀 해제 및 오버레이 닫기
        googleMap.setOnMapClickListener {
            resetMapState()
        }

        // 지도 위 마커를 누를 경우
        googleMap.setOnMarkerClickListener { clickedMarker ->
            // 마커 태그에 저장해둔 간략 정보 가져오기
            val pinSimpleData = clickedMarker.tag as? RecordPinResponseDto
                ?: return@setOnMarkerClickListener false

            // 기록 상세보기 API 호출
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.getMapDetail(pinSimpleData.recordId)

                    if (_binding == null) return@launch

                    if (response.isSuccessful && response.body() != null) {
                        val detailData = response.body()!!
                        // 오버레이 출력 및 마커 강조
                        handleMarkerClick(clickedMarker, detailData)
                    }
                    // 요청 실패
                    else {
                        Toast.makeText(requireContext(), "상세 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Log.e("MapClick", "API 호출 실패", e)
                    if (context != null) {
                        Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            true
        }

        // 최초 실행 시 맵 전체 화면 띄우기(모든 마커 화면에 로드)
        fetchAndShowPins()
    }

    // 마커가 클릭 됐을 경우 시각적 효과 및 데이터 바인딩
    private fun handleMarkerClick(clickedMarker: Marker, pinData: RecordDetailDto) {
        binding.fabAddPin.visibility = View.GONE
        // 이전에 선택된 마커가 있다면 원래 크기로 복구
        selectedMarker?.let { prevMarker ->
            if (prevMarker != clickedMarker) {
                lifecycleScope.launch {
                    val originalBitmap = BitmapUtil.createBitmapFromView(requireContext(), (prevMarker.tag as RecordPinResponseDto).thumbnailUrl, isSelected = false)
                    prevMarker.setIcon(BitmapDescriptorFactory.fromBitmap(originalBitmap))
                }
            }
        }
        selectedMarker = clickedMarker

        // 현재 선택된 마커를 크게 키움
        lifecycleScope.launch {
            val bigBitmap = BitmapUtil.createBitmapFromView(requireContext(), pinData.thumbnail, isSelected = true)
            clickedMarker.setIcon(BitmapDescriptorFactory.fromBitmap(bigBitmap))
            clickedMarker.zIndex = 1.0f
        }

        // 선택된 마커 제외 숨김 처리(집중 효과)
        activeMarkers.forEach { marker ->
            marker.isVisible = (marker == clickedMarker)
        }

        // 카메라를 마커 위치로 이동
        val cameraUpdate = CameraUpdateFactory.newLatLng(
            LatLng(
                clickedMarker.position.latitude - 0.002,  // 오버레이 크기를 고려하여 위도 조정
                clickedMarker.position.longitude
            )
        )
        googleMap.animateCamera(cameraUpdate)

        // 오버레이 UI 업데이트
        showPinOverlay(pinData)
    }

    // 맵 상태 초기화
    private fun resetMapState() {
        binding.fabAddPin.visibility = View.VISIBLE
        binding.pinOverlay.root.visibility = View.GONE

        // 모든 마커 보이기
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

    // API에서 핀 데이터 확보 후 지도에 뿌리기
    private fun fetchAndShowPins() {
        googleMap.clear() // 기존 마커 제거

        lifecycleScope.launch {
            try {
                // 현재 모드에 따라 호출할 API 분기
                val pinList = if (currentMode == Mode.MY) {
                    getMyPins()
                } else {
                    getOtherUserPins()
                }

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

    // 오버레이(바텀시트 스타일)에 데이터 바인딩
    private fun showPinOverlay(detail: RecordDetailDto) {
        binding.pinOverlay.root.visibility = View.VISIBLE

        // 텍스트 데이터 바인딩
        binding.pinOverlay.tvSongTitle.text = detail.title
        binding.pinOverlay.tvArtist.text = detail.artist
        binding.pinOverlay.tvContent.text = detail.content
        binding.pinOverlay.tvDate.text = detail.recordDate

        // 이미지 데이터 바인딩
        val container = binding.pinOverlay.imageContainer
        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }

        val hasThumbnail = !detail.thumbnail.isNullOrBlank()
        val hasImages = !detail.imageUrls.isNullOrEmpty()

        if (hasThumbnail || hasImages) {
            binding.pinOverlay.scrollImages.visibility = View.VISIBLE
            // 앨범 아트 로드
            if (hasThumbnail) {
                binding.pinOverlay.ivAlbumArt.visibility = View.VISIBLE
                Glide.with(this).load(detail.thumbnail).centerCrop().into(binding.pinOverlay.ivAlbumArt)
            } else {
                binding.pinOverlay.ivAlbumArt.visibility = View.GONE
            }

            // 사용자가 업로드한 추가 이미지들이 있으면 로드
            detail.imageUrls?.forEach { relativePath ->
                val view = layoutInflater.inflate(R.layout.item_overlay_image, container, false)
                val iv = view.findViewById<ImageView>(R.id.ivImage)

                val fullUrl = if (relativePath.startsWith("http")) relativePath
                else "${RetrofitClient.BASE_URL}${relativePath.removePrefix("/")}"

                Glide.with(this).load(fullUrl).centerCrop()
                    .placeholder(R.color.gray_light).error(R.color.gray_light).into(iv)
                container.addView(view)
            }

            // 추가 이미지들이 없을 경우 레이아웃 처리
            val firstCard = container.getChildAt(0)
            firstCard.visibility = if(hasThumbnail) View.VISIBLE else View.GONE

        } else {
            binding.pinOverlay.scrollImages.visibility = View.GONE
        }

        // 외부 음악 링크 버튼 클릭 리스너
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

        // 액션 버튼 처리 (내 핀 보기 -> 삭제, 다른 유저 핀 보기 -> 좋아요)
        val actionBtn = binding.pinOverlay.btnDelete
        val actionIcon = binding.pinOverlay.ivActionIcon

        actionBtn.setOnClickListener(null)

        if (currentMode == Mode.MY) {
            // 삭제
            actionIcon.setImageResource(android.R.drawable.ic_menu_delete)
            actionIcon.setColorFilter(Color.parseColor("#BDBDBD"))
            actionBtn.setBackgroundResource(R.drawable.bg_btn_circle)

            actionBtn.setOnClickListener {
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.deleteRecord(detail.recordId)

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
            // 좋아요
            actionIcon.setImageResource(R.drawable.ic_emotion)

            // 좋아요 UI 업데이트용 내부 함수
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

    // 비동기로 커스텀 마커 이미지 생성 및 지도에 추가
    private fun addMarkersToMap(pinList: List<RecordPinResponseDto>) {
        markerLoadingJob?.cancel() // 이전 작업 취소

        activeMarkers.clear() // 기존 관리 리스트 비우기

        markerLoadingJob = lifecycleScope.launch {
            // 여러 개의 마커 이미지 동시 생성(병렬 처리로 속도 향상)
            val deferredMarkers = pinList.map { pin ->
                async {
                    // 뷰를 그려서 비트맵으로 변환, 기본 상태는 isSelected = false
                    val bitmap = BitmapUtil.createBitmapFromView(requireContext(), pin.thumbnailUrl, isSelected = false)
                    Pair(pin, bitmap)
                }
            }

            // 모든 이미지 생성이 끝날 때까지 대기
            val loadedMarkers = deferredMarkers.awaitAll()

            // 생성된 비트맵으로 UI 갱신
            loadedMarkers.forEach { (pin, bitmap) ->
                val marker = googleMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(pin.latitude, pin.longitude))
                        .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
                        .title(pin.recordId.toString())
                )
                marker?.tag = pin // 마커 객체에 데이터 심어두기

                // 리스트에 추가 (나중에 숨기거나 찾을 때 씀)
                marker?.let { activeMarkers.add(it) }
            }
        }
    }

    // UI 헬퍼 메서드: 탭 스타일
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

    // UI 헬퍼 메서드: 버튼 및 오버레이
    private fun applyModeUI() {
        binding.btnMyLocation.visibility = View.VISIBLE
        binding.fabAddPin.visibility = View.VISIBLE

        if (currentMode == Mode.MY) {
            binding.fabAddPin.setImageResource(android.R.drawable.ic_input_add)

        } else {
            binding.fabAddPin.setImageResource(R.drawable.ic_hamburger)
            binding.pinOverlay.root.visibility = View.GONE
        }
    }

    // 위치 권한 및 이동 관련 메서드들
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

    // 권한 확인 후 현재 위치 받아오기 (콜백)
    private fun getCurrentLocationAndThen(onDone: () -> Unit) {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }

    // 화면 종료
    // _binding을 null로 만들어 메모리 누수 방지
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}