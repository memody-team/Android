package com.guru2.memody.record

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class MusicSearchActivity : AppCompatActivity() {
    lateinit var searchText : EditText; lateinit var searchButton: ImageButton
    lateinit var btnBack : ImageView
    private val api = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        searchText = findViewById<EditText>(R.id.et_search)
        searchButton = findViewById<ImageButton>(R.id.iv_search_icon)
        btnBack = findViewById<ImageView>(R.id.btn_back)

        // 검색 버튼 클릭 리스너
        searchButton.setOnClickListener {
            performSearch(searchText.text.toString())
        }

        // 뒤로가기 버튼 클릭 리스너
        btnBack.setOnClickListener {
            finish()
        }
    }

    // 검색 버튼 클릭 시 서버 통신
    private fun performSearch(query: String) {
        if (query.isBlank()) {
            Toast.makeText(this, "검색어를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = api.searchMusic(query)
                if (!response.isSuccessful) {
                    Log.e("API_TEST", "response failed: ${response.code()}")
                    return@launch
                }

                val musics = response.body().orEmpty()
                if (musics.isEmpty()) {
                    Log.e("API_TEST", "music list is empty")
                    Toast.makeText(this@MusicSearchActivity, "'$query'에 대한 검색 결과가 없습니다.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // 검색 완료 시 다음 화면(Music Search Activity)으로 이동 및 데이터 전달
                val intent = Intent(this@MusicSearchActivity, SearchResultActivity::class.java)
                intent.putExtra("SEARCH_QUERY", query)
                intent.putParcelableArrayListExtra(
                    "SEARCH_RESULT",
                    ArrayList(musics)
                )

                startActivity(intent)
                overridePendingTransition(0, 0)

            } catch (e: Exception) {
                Log.e("API_TEST", "search exception", e)
            }
        }
    }


}