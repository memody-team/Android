package com.guru2.memody.record

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.guru2.memody.MainActivity // ★ MainActivity 경로 확인 필요
import com.guru2.memody.R
import com.guru2.memody.adapter.PhotoAdapter
import com.guru2.memody.model.MusicPinRequestDto
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.ui.HomeActivity
import com.guru2.memody.record.MapFragment
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import kotlin.jvm.java

class MusicPinActivity : AppCompatActivity() {

    private lateinit var btnSubmit: TextView
    private lateinit var photoAdapter: PhotoAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoAdapter.addPhoto(uri)

            // 사진 추가 시 리스트 맨 끝으로 스크롤 이동
            val rv = findViewById<RecyclerView>(R.id.rv_photo_list)
            rv.post {
                rv.smoothScrollToPosition(photoAdapter.itemCount - 1)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_music_pin)

        // --- 뷰 연결 ---
        val tvTitle = findViewById<TextView>(R.id.tv_song_title)
        val tvArtist = findViewById<TextView>(R.id.tv_artist_name)
        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnClose = findViewById<ImageView>(R.id.btn_close)
        val tvTextCount = findViewById<TextView>(R.id.tv_text_count)
        val etMemo = findViewById<EditText>(R.id.et_memo)
        val rvPhotoList = findViewById<RecyclerView>(R.id.rv_photo_list)
        // LinearLayout(버튼 역할) 가져오기
        val locationCurrent = findViewById<android.widget.LinearLayout>(R.id.btn_current_location)
        btnSubmit = findViewById(R.id.btn_submit)

        val musicId = intent.getLongExtra("MUSIC_ID", -1)
        val title = intent.getStringExtra("SONG_TITLE") ?: "제목 없음"
        val artist = intent.getStringExtra("SONG_ARTIST") ?: "아티스트"
        val imageUrl = intent.getStringExtra("SONG_IMAGE")

        // 위치 변수 (기본값 또는 인텐트 값)
        var latitude = intent.getDoubleExtra("LATITUDE", 37.5665)
        var longitude = intent.getDoubleExtra("LONGITUDE", 126.9780)

        tvTitle.text = title
        tvArtist.text = artist

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        photoAdapter = PhotoAdapter(
            albumArtUrl = imageUrl,
            onAddClick = {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemoveClick = { position ->
                photoAdapter.removePhoto(position)
            }
        )
        rvPhotoList.adapter = photoAdapter

        btnBack.setOnClickListener { finish() }
        btnClose.setOnClickListener { finish() }

        etMemo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                tvTextCount.text = "$length/50"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 1. "현재 위치 설정" 버튼 클릭 시 -> 좌표만 갱신
        locationCurrent.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    1001
                )
                return@setOnClickListener
            }

            // 위치 가져오기 시도
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    Toast.makeText(this, "현재 위치로 설정되었습니다.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "위치 정보를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        } // locationCurrent 리스너 끝

        // 2. "음악 핀하기" 버튼 클릭 시 -> 업로드 수행
        btnSubmit.setOnClickListener {
            val content = etMemo.text.toString()

            if (content.isEmpty()) {
                Toast.makeText(this, "내용을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentPhotos = photoAdapter.getPhotoList()

            // 중복 클릭 방지
            btnSubmit.isEnabled = false
            btnSubmit.text = "업로드 중..."

            // 현재 설정된 latitude, longitude를 사용하여 업로드
            uploadFeed(
                musicId = musicId,
                content = content,
                latitude = latitude,
                longitude = longitude,
                images = currentPhotos
            )
        }
    }

    private fun uploadFeed(musicId: Long, content: String, latitude: Double, longitude: Double, images: List<Uri>) {
        lifecycleScope.launch {
            try {
                // 1. JSON 데이터 준비
                val requestData = MusicPinRequestDto(musicId, latitude, longitude, content)
                val jsonString = Gson().toJson(requestData)
                val requestBody = jsonString.toRequestBody("application/json".toMediaTypeOrNull())

                val imageParts = images.mapNotNull { uri ->
                    val file = uriToFile(uri)
                    file?.let {
                        val requestFile = it.asRequestBody("image/jpeg".toMediaTypeOrNull())
                        MultipartBody.Part.createFormData("images", it.name, requestFile)
                    }
                }

                val apiService = RetrofitClient.instance
                val response = apiService.recordMusic(
                    request = requestBody,
                    images = if (imageParts.isEmpty()) null else imageParts
                )

                if (response.isSuccessful) {
                    Toast.makeText(this@MusicPinActivity, "업로드 성공!", Toast.LENGTH_SHORT).show()
                    val data = response.body()

                    val intent = Intent(this@MusicPinActivity, HomeActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    intent.putExtra("recordedPin", data)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@MusicPinActivity, "업로드 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                    btnSubmit.isEnabled = true
                    btnSubmit.text = "음악 핀하기"
                }

            } catch (e: Exception) {
                Log.e("Upload", "Error", e)
                Toast.makeText(this@MusicPinActivity, "에러 발생: ${e.message}", Toast.LENGTH_SHORT).show()
                btnSubmit.isEnabled = true
                btnSubmit.text = "음악 핀하기"
            }
        }
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("upload", ".jpg", cacheDir)
            val outputStream = FileOutputStream(tempFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}