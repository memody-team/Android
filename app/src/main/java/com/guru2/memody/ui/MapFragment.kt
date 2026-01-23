//package com.guru2.memody.ui
//
//import android.os.Bundle
//import android.view.View
//import androidx.fragment.app.Fragment
//import androidx.lifecycle.lifecycleScope
//import androidx.recyclerview.widget.GridLayoutManager
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.guru2.memody.R
//import com.guru2.memody.adapter.OtherPinListAdapter
//import com.guru2.memody.adapter.PinPhotoAdapter
//import com.guru2.memody.data.DatabaseProvider
//import com.guru2.memody.data.PinEntity
//import com.guru2.memody.databinding.FragmentMapBinding
//import com.guru2.memody.databinding.ViewPinOverlayBinding
//import com.naver.maps.geometry.LatLng
//import com.naver.maps.map.CameraUpdate
//import com.naver.maps.map.LocationTrackingMode
//import com.naver.maps.map.NaverMap
//import com.naver.maps.map.OnMapReadyCallback
//import com.naver.maps.map.overlay.Marker
//import com.naver.maps.map.util.FusedLocationSource
//import kotlinx.coroutines.flow.collectLatest
//import kotlinx.coroutines.launch
//
//class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {
//
//    private var _binding: FragmentMapBinding? = null
//    private val binding get() = _binding!!
//
//    private var overlayBinding: ViewPinOverlayBinding? = null
//
//    private var naverMap: NaverMap? = null
//    private val markers = mutableListOf<Marker>()
//
//    private val myUid = "user_me"
//    private val myName = "임"
//
//    private lateinit var locationSource: FusedLocationSource
//
//    private var mode: Mode = Mode.MY
//    enum class Mode { MY, OTHER }
//
//    private lateinit var otherPinAdapter: OtherPinListAdapter
//
//    private val photoAdapter = PinPhotoAdapter()
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        _binding = FragmentMapBinding.bind(view)
//        overlayBinding = ViewPinOverlayBinding.bind(binding.pinOverlay.root)
//
//        locationSource = FusedLocationSource(this, 1000)
//
//        binding.mapView.onCreate(savedInstanceState)
//        binding.mapView.getMapAsync(this)
//
//        // ===== 다른 유저 리스트 RecyclerView =====
//        otherPinAdapter = OtherPinListAdapter { clickedPin ->
//
//            // OTHER 모드에서는 내 핀 overlay 절대 뜨면 안 됨
//            binding.pinOverlay.root.visibility = View.GONE
//
//            // 지도 카메라 이동
//            val target = LatLng(clickedPin.lat, clickedPin.lng)
//            naverMap?.moveCamera(CameraUpdate.scrollAndZoomTo(target, 16.0))
//
//            // 상세 바텀시트
//            OtherPinDetailBottomSheetFragment.newInstance(clickedPin.id)
//                .show(parentFragmentManager, "OtherPinDetailBottomSheet")
//        }
//
//
//        val grid = GridLayoutManager(requireContext(), 2)
//        grid.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
//            override fun getSpanSize(position: Int): Int {
//                return if (otherPinAdapter.getItemViewType(position) == 0) 2 else 1
//            }
//        }
//
//        binding.rvOtherPins.layoutManager = grid
//        binding.rvOtherPins.adapter = otherPinAdapter
//
//        // ===== overlay 사진 RV는 1번만 세팅 =====
//        overlayBinding?.rvPhotos?.apply {
//            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
//            adapter = photoAdapter
//        }
//
//        // ===== 토글 =====
//        binding.btnMyPin.setOnClickListener {
//            mode = Mode.MY
//            applyModeUI()
//            refreshPins()
//        }
//
//        binding.btnOtherPin.setOnClickListener {
//            mode = Mode.OTHER
//            applyModeUI()
//            refreshPins()
//        }
//
//        // ❗ OTHER 모드에서는 리스트가 핵심이니까 "닫기"를 눌러도 OTHER면 다시 보이게 처리
//        binding.btnCloseOtherList.setOnClickListener {
//            if (mode == Mode.OTHER) {
//                binding.otherListOverlay.visibility = View.VISIBLE
//            } else {
//                binding.otherListOverlay.visibility = View.GONE
//            }
//        }
//
//        // ===== 내 위치 버튼 =====
//        binding.btnMyLocation.setOnClickListener {
//            runCatching {
//                naverMap?.locationTrackingMode = LocationTrackingMode.Follow
//            }
//        }
//
//        // ===== + 버튼(핀 추가) =====
//        binding.fabAddPin.setOnClickListener {
//            val center = naverMap?.cameraPosition?.target ?: return@setOnClickListener
//            PinWriteBottomSheetFragment.newInstance(
//                myUid = myUid,
//                myName = myName,
//                lat = center.latitude,
//                lng = center.longitude
//            ).show(parentFragmentManager, "PinWriteBottomSheet")
//        }
//
//        // 메뉴 버튼 (TODO)
//        binding.btnMenu.setOnClickListener {
//            // TODO
//        }
//
//        // ===== DB observe =====
//        lifecycleScope.launch {
//            val dao = DatabaseProvider.get(requireContext()).pinDao()
//            dao.observeAllPins().collectLatest { pins ->
//                if (naverMap != null) renderPins(pins)
//                otherPinAdapter.submitPins(pins, myUid)
//            }
//        }
//
//        // 초기 UI
//        applyModeUI()
//    }
//
//    /** ✅ 모드에 따라 UI 제어 (너가 원하는 핵심) */
//    private fun applyModeUI() {
//        if (mode == Mode.MY) {
//            // 토글 스타일
//            binding.btnMyPin.setTextColor(0xFFFFFFFF.toInt())
//            binding.btnOtherPin.setTextColor(0xFFCFCFCF.toInt())
//            binding.btnMyPin.setBackgroundResource(R.drawable.bg_toggle_selected)
//            binding.btnOtherPin.setBackgroundResource(android.R.color.transparent)
//
//            // ✅ MY 모드에서만 보여야 하는 버튼들
//            binding.btnMyLocation.visibility = View.VISIBLE
//            binding.fabAddPin.visibility = View.VISIBLE
//
//            // 리스트는 숨김
//            binding.otherListOverlay.visibility = View.GONE
//
//            // overlay는 기본 숨김
//            binding.pinOverlay.root.visibility = View.GONE
//
//        } else {
//            // 토글 스타일
//            binding.btnMyPin.setTextColor(0xFFCFCFCF.toInt())
//            binding.btnOtherPin.setTextColor(0xFFFFFFFF.toInt())
//            binding.btnOtherPin.setBackgroundResource(R.drawable.bg_toggle_selected)
//            binding.btnMyPin.setBackgroundResource(android.R.color.transparent)
//
//            // ❌ OTHER 모드에서는 숨김
//            binding.btnMyLocation.visibility = View.GONE
//            binding.fabAddPin.visibility = View.GONE
//
//            // ✅ OTHER 모드에서는 리스트가 항상 보여야 함
//            binding.otherListOverlay.visibility = View.VISIBLE
//
//            // MY overlay는 숨김
//            binding.pinOverlay.root.visibility = View.GONE
//        }
//    }
//
//    private fun refreshPins() {
//        val dao = DatabaseProvider.get(requireContext()).pinDao()
//        lifecycleScope.launch {
//            val pins = dao.getAllPinsOnce()
//            renderPins(pins)
//            otherPinAdapter.submitPins(pins, myUid)
//        }
//    }
//
//    private fun renderPins(allPins: List<PinEntity>) {
//        val map = naverMap ?: return
//
//        markers.forEach { it.map = null }
//        markers.clear()
//
//        val filtered = if (mode == Mode.MY) {
//            allPins.filter { it.ownerUserId == myUid }
//        } else {
//            allPins.filter { it.ownerUserId != myUid }
//        }
//
//        filtered.forEach { pin ->
//            val marker = Marker().apply {
//                position = LatLng(pin.lat, pin.lng)
//                this.map = map
//
//                setOnClickListener {
//                    if (mode == Mode.MY) {
//                        showPinOverlay(pin)
//                    } else {
//                        // ✅ OTHER 모드에서는 내 핀 overlay 절대 뜨면 안 됨
//                        binding.pinOverlay.root.visibility = View.GONE
//
//                        OtherPinDetailBottomSheetFragment.newInstance(pin.id)
//                            .show(parentFragmentManager, "OtherPinDetailBottomSheet")
//                    }
//                    true
//                }
//            }
//            markers.add(marker)
//        }
//    }
//
//    private fun showPinOverlay(pin: PinEntity) {
//        val ob = overlayBinding ?: return
//
//        binding.pinOverlay.root.visibility = View.VISIBLE
//
//        ob.tvTitle.text = pin.trackTitle
//        ob.tvArtist.text = pin.artistName
//        ob.tvMemo.text = pin.memo
//
//        // ✅ albumCoverResName 기반으로 리소스 id 찾기
//        val coverResId = resources.getIdentifier(
//            pin.albumCoverResName,
//            "drawable",
//            requireContext().packageName
//        )
//
//        // 못 찾으면 더미로 fallback
//        val finalCover = if (coverResId != 0) coverResId else R.drawable.dummy_cover_1
//
//        // ✅ 이제 핀마다 다른 커버가 보임
//        photoAdapter.submitList(listOf(finalCover))
//
//        ob.btnDelete.visibility = View.VISIBLE
//        ob.btnDelete.setOnClickListener {
//            lifecycleScope.launch {
//                val dao = DatabaseProvider.get(requireContext()).pinDao()
//                dao.deleteById(pin.id)
//                binding.pinOverlay.root.visibility = View.GONE
//            }
//        }
//    }
//
//    override fun onMapReady(map: NaverMap) {
//        naverMap = map
//
//        map.locationSource = locationSource
//        map.uiSettings.isLocationButtonEnabled = false
//
//        map.moveCamera(CameraUpdate.scrollTo(LatLng(37.5563, 126.9236)))
//
//        // ✅ 지도 터치 시: MY는 overlay 닫기 / OTHER는 리스트 유지
//        map.setOnMapClickListener { _, _ ->
//            if (mode == Mode.MY) {
//                binding.pinOverlay.root.visibility = View.GONE
//            }
//        }
//
//        seedOtherPinsIfEmpty()
//        refreshPins()
//    }
//
//    private fun seedOtherPinsIfEmpty() {
//        lifecycleScope.launch {
//            val dao = DatabaseProvider.get(requireContext()).pinDao()
//            val all = dao.getAllPinsOnce()
//
//            val hasOther = all.any { it.ownerUserId != myUid }
//            if (hasOther) return@launch
//
//            dao.insert(
//                PinEntity(
//                    ownerUserId = "user_other_1",
//                    ownerName = "이땡땡땡땡땡땡땡땡",
//                    lat = 37.5565,
//                    lng = 126.9238,
//                    createdAt = System.currentTimeMillis(),
//                    trackTitle = "with the IE (way up)",
//                    artistName = "제니",
//                    albumCoverResName = "dummy_cover_2",
//                    memo = "어쩌고 저쩌고 어쩌고 저쩌고...",
//                    placePhotoUri = null,
//                    likeCount = 9999,
//                    isLikedByMe = false
//                )
//            )
//        }
//    }
//
//    // ===== MapView 생명주기 =====
//    override fun onStart() {
//        super.onStart()
//        binding.mapView.onStart()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        binding.mapView.onResume()
//    }
//
//    override fun onPause() {
//        binding.mapView.onPause()
//        super.onPause()
//    }
//
//    override fun onStop() {
//        binding.mapView.onStop()
//        super.onStop()
//    }
//
//    override fun onDestroyView() {
//        binding.mapView.onDestroy()
//        overlayBinding = null
//        _binding = null
//        super.onDestroyView()
//    }
//
//    override fun onLowMemory() {
//        super.onLowMemory()
//        binding.mapView.onLowMemory()
//    }
//}
