package com.guru2.memody.record

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.guru2.memody.R

class MusicSearchActivity : AppCompatActivity() {
    lateinit var searchText : EditText; lateinit var searchButton: ImageButton
    lateinit var btnBack : ImageButton
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        searchText = findViewById<EditText>(R.id.et_search)
        searchButton = findViewById<ImageButton>(R.id.iv_search_icon)
        btnBack = findViewById<ImageButton>(R.id.btn_back)


        searchButton.setOnClickListener {
            performSearch(searchText.text.toString())
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun performSearch(query: String) {
        val intent = Intent(this, SearchResultActivity::class.java)
        intent.putExtra("SEARCH_QUERY", query) // 검색어 전달
        startActivity(intent)

        overridePendingTransition(0, 0)
    }
}