package com.guru2.memody.record

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.guru2.memody.R
import com.guru2.memody.model.MusicListResponseDto
import com.guru2.memody.network.ApiService
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.ui.HomeActivity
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


        searchButton.setOnClickListener {
            performSearch(searchText.text.toString())
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun performSearch(query: String) {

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
                    finish()
                    return@launch
                }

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