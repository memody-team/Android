package com.guru2.memody.record

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Glide import 추가
import com.guru2.memody.R
import com.guru2.memody.model.MusicListResponseDto

class SearchResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_result)

        val rvSearchResults = findViewById<RecyclerView>(R.id.rv_search_results)
        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnClear = findViewById<ImageView>(R.id.btn_clear_search)
        val etSearch = findViewById<EditText>(R.id.et_search)

        val query = intent.getStringExtra("SEARCH_QUERY") ?: ""
        etSearch.setText(query)

        // DTO 리스트 받기
        val musicList = intent.getParcelableArrayListExtra<MusicListResponseDto>("SEARCH_RESULT") ?: emptyList()

        // ★ [수정] DTO에서 썸네일 URL도 함께 추출 (it.thumbnailUrl 부분은 실제 DTO 변수명으로 바꾸세요!)
        val songList = musicList.map {
            Song(
                title = it.name,
                artist = it.artist,
                imageUrl = it.thumbnailUrl // <-- 예: dto.albumArt, dto.image 등 실제 변수명 입력
            )
        }

        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = SearchAdapter(songList) // 여기서 만든 songList 사용

        btnBack.setOnClickListener { finish() }
        btnClear.setOnClickListener { etSearch.text.clear(); finish() }
    }

    // ★ [수정] 썸네일 URL을 담을 변수(imageUrl) 추가
    data class Song(
        val title: String,
        val artist: String,
        val imageUrl: String?
    )

    class SearchAdapter(private val songList: List<Song>) : RecyclerView.Adapter<SearchAdapter.SongViewHolder>() {

        class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tv_song_title)
            val tvArtist: TextView = view.findViewById(R.id.tv_artist_name)
            val ivAlbumArt: ImageView = view.findViewById(R.id.iv_album_art)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false)
            return SongViewHolder(view)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songList[position]
            holder.tvTitle.text = song.title
            holder.tvArtist.text = song.artist

            Glide.with(holder.itemView.context)
                .load(song.imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(holder.ivAlbumArt)
        }

        override fun getItemCount() = songList.size
    }
}