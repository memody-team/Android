package com.guru2.memody.record


import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.guru2.memody.R

class MusicPinActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_music_pin)

        val tvTitle = findViewById<TextView>(R.id.tv_song_title)
        val tvArtist = findViewById<TextView>(R.id.tv_artist_name)
        val ivAlbumArt = findViewById<ImageView>(R.id.iv_album_art)
        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnClose = findViewById<ImageView>(R.id.btn_close)
        val etMemo = findViewById<EditText>(R.id.et_memo)
        val tvTextCount = findViewById<TextView>(R.id.tv_text_count)
        val btnSubmit = findViewById<TextView>(R.id.btn_submit)

        val title = intent.getStringExtra("SONG_TITLE") ?: "제목 없음"
        val artist = intent.getStringExtra("SONG_ARTIST") ?: "아티스트"
        val imageUrl = intent.getStringExtra("SONG_IMAGE")

        // 3. UI 업데이트
        tvTitle.text = title
        tvArtist.text = artist

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background) // 기본 이미지
            .centerCrop()
            .into(ivAlbumArt)

        // 4. 정사각형 비율 맞추기 (이미지 영역)
        val layoutImages = findViewById<android.widget.LinearLayout>(R.id.layout_images)
        layoutImages.post {
            // 가로 너비의 절반 정도로 높이를 설정하여 정사각형 느낌 내기
            val width = layoutImages.width
            val params = layoutImages.layoutParams
            params.height = (width / 2) - 16 // 마진 고려해서 조절
            layoutImages.layoutParams = params
        }

        // 5. 글자 수 세기 (0/50)
        etMemo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                tvTextCount.text = "$length/50"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 6. 클릭 리스너
        btnBack.setOnClickListener { finish() }
        btnClose.setOnClickListener { finish() } // 혹은 메인으로 이동

        btnSubmit.setOnClickListener {
            // 여기에 '음악 핀하기' 완료 로직 작성 (예: 서버 전송)
        }
    }
}