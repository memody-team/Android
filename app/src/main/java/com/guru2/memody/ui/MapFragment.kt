package com.guru2.memody.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import com.bumptech.glide.request.transition.Transition
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.location.LocationManagerCompat.getCurrentLocation
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.guru2.memody.R
import com.guru2.memody.data.DatabaseProvider
import com.guru2.memody.data.PinEntity
import com.guru2.memody.databinding.FragmentMapBinding
import com.guru2.memody.model.RecordPinResponseDto
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.record.MusicSearchActivity
import com.guru2.memody.ui.OtherPinDetailBottomSheetFragment
import com.guru2.memody.ui.PinWriteBottomSheetFragment
import kotlinx.coroutines.launch
import com.guru2.memody.util.BitmapUtil
import com.google.android.gms.maps.model.MapStyleOptions
import android.content.res.Resources

class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var googleMap: GoogleMap

    private val LOCATION_PERMISSION_REQUEST = 1001

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val markers = mutableListOf<Marker>()

    private val myUid = "user_me"
    private val myName = "임"

    private var mode: Mode = Mode.MY
    enum class Mode { MY, OTHER }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentMapBinding.bind(view)

        lifecycleScope.launch {
            val pinList = getMyPins()

            if(pinList != null){
                Log.d("MapSuccess", "핀 개수 ${pinList.size}")
                addMarkersToMap(pinList)
            } else {
                Toast.makeText(requireContext(), "데이터를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireContext())

        val mapFragment =
            childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnMyPin.setOnClickListener {
            mode = Mode.MY
            applyModeUI()
            refreshPins()
        }

        binding.btnOtherPin.setOnClickListener {
            mode = Mode.OTHER
            applyModeUI()
            refreshPins()
        }

        binding.btnMyLocation.setOnClickListener {
            if (hasLocationPermission()) {
                moveToMyLocation()
            } else {
                requestLocationPermission()
            }
        }

        binding.fabAddPin.setOnClickListener launch@{
            getCurrentLocationAndThen {
                startActivity(Intent(requireContext(), MusicSearchActivity::class.java))
            }
        }

        applyModeUI()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        try {
            val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(
                    requireContext(), R.raw.map_style_dark
                )
            )
            if (!success) {
                Log.e("MapStyle", "Style parsing failed.")
            }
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
            if (mode == Mode.MY) {
                binding.pinOverlay.root.visibility = View.GONE
            }
        }

        refreshPins()
    }

    private fun moveToMyLocation() {
        if (!hasLocationPermission()) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location ?: return@addOnSuccessListener

            val myLatLng = LatLng(location.latitude, location.longitude)

            googleMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(myLatLng, 16f)
            )

            googleMap.addMarker(
                MarkerOptions()
                    .position(myLatLng)
                    .title("내 위치")
            )
        }
    }

    private fun refreshPins() {
        lifecycleScope.launch {
            val dao = DatabaseProvider.get(requireContext()).pinDao()
            renderPins(dao.getAllPinsOnce())
        }
    }

    private fun renderPins(pins: List<PinEntity>) {
        markers.forEach { it.remove() }
        markers.clear()

        val filtered = if (mode == Mode.MY) {
            pins.filter { it.ownerUserId == myUid }
        } else {
            pins.filter { it.ownerUserId != myUid }
        }

        filtered.forEach { pin ->
            val marker = googleMap.addMarker(
                MarkerOptions()
                    .position(LatLng(pin.lat, pin.lng))
            )

            marker?.tag = pin
            marker?.let { markers.add(it) }
        }

        googleMap.setOnMarkerClickListener { marker ->
            val pin = marker.tag as? PinEntity ?: return@setOnMarkerClickListener false

            if (mode == Mode.MY) {
                showPinOverlay(pin)
            } else {
                OtherPinDetailBottomSheetFragment
                    .newInstance(pin.id)
                    .show(parentFragmentManager, "OtherPinDetail")
            }
            true
        }
    }

    private fun applyModeUI() {
        if (mode == Mode.MY) {
            binding.btnMyLocation.visibility = View.VISIBLE
            binding.fabAddPin.visibility = View.VISIBLE
            binding.otherListOverlay.visibility = View.GONE
        } else {
            binding.btnMyLocation.visibility = View.GONE
            binding.fabAddPin.visibility = View.GONE
            binding.otherListOverlay.visibility = View.VISIBLE
        }
    }

    private fun showPinOverlay(pin: PinEntity) {
        binding.pinOverlay.root.visibility = View.VISIBLE
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        requestPermissions(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            moveToMyLocation()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun getCurrentLocationAndThen(onDone: () -> Unit) {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    Log.d("GPS", "위도=${location.latitude}, 경도=${location.longitude}")
                }
                onDone()
            }
            .addOnFailureListener {
                onDone()
            }
    }

    suspend fun getMyPins(): List<RecordPinResponseDto>? {
        return try {
            val api = RetrofitClient.instance
            val response = api.getMyMap()

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("MapError", "Response fail: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("MapError", "Network fail", e)
            null
        }
    }

    private fun addCustomMarker(pinData: RecordPinResponseDto) {

        val markerView = LayoutInflater.from(requireContext()).inflate(R.layout.item_custom_marker, null)
        val ivMarkerImage = markerView.findViewById<ImageView>(R.id.iv_marker_image)

        Glide.with(this)
            .asBitmap()
            .load(pinData.thumbnailUrl)
            .override(100, 100)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    ivMarkerImage.setImageBitmap(resource)

                    val markerBitmap = BitmapUtil.createBitmapFromView(markerView)

                    val marker = googleMap.addMarker(
                        MarkerOptions()
                            .position(LatLng(pinData.latitude, pinData.longitude))
                            .icon(BitmapDescriptorFactory.fromBitmap(markerBitmap))
                            .title(pinData.recordId.toString())
                    )

                    marker?.tag = pinData
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    private fun addMarkersToMap(pinList: List<RecordPinResponseDto>) {
        pinList.forEach { pin ->
            addCustomMarker(pin)
        }
    }


}

