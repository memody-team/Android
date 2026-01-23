package com.example.memody.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.memody.databinding.ActivityMusicSearchBinding

class MusicSearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMusicSearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMusicSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSelectMusic.setOnClickListener {
            val result = Intent().apply {
                putExtra("musicId", "m_001")
                putExtra("title", "with the IE (way up)")
                putExtra("artist", "제니")
                putExtra("coverResName", "dummy_cover_1")
            }
            setResult(RESULT_OK, result)
            finish()
        }
    }
}
