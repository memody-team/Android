package com.guru2.memody.record

import android.content.Intent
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
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.model.MusicListResponseDto

class SearchResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_result)

        // 뷰 초기화
        val rvSearchResults = findViewById<RecyclerView>(R.id.rv_search_results)
        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnClear = findViewById<ImageView>(R.id.btn_clear_search)
        val etSearch = findViewById<EditText>(R.id.et_search)

        // 이전 화면에서 검색어 받아오기
        val query = intent.getStringExtra("SEARCH_QUERY") ?: ""
        etSearch.setText(query)

        // 검색 결과 리스트 받기
        val musicList = intent.getParcelableArrayListExtra<MusicListResponseDto>("SEARCH_RESULT") ?: emptyList()

        // API에서 받은 Dto를 내부 전용 데이터 클래스 Song으로 매핑
        val songList = musicList.map {
            Song(
                musicId = it.musicId,
                title = it.name,
                artist = it.artist,
                imageUrl = it.thumbnailUrl
            )
        }

        // 뒤로가기 버튼 클릭 리스너
        btnBack.setOnClickListener {
            finish()
        }

        // 검색 취소 및 돌아가기
        btnClear.setOnClickListener {
            finish()
        }

        //리사이클러 뷰 설정, 어뎁터 연결 및 클릭 리스너 설정
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = SearchAdapter(songList) { selectedSong ->

            // 화면 이동(리스크 아이템 클릭 시 음악 기록 화면으로 이동)
            val intent = Intent(this, MusicPinActivity::class.java)

            // 데이터 전달
            intent.putExtra("MUSIC_ID", selectedSong.musicId)
            intent.putExtra("SONG_TITLE", selectedSong.title)
            intent.putExtra("SONG_ARTIST", selectedSong.artist)
            intent.putExtra("SONG_IMAGE", selectedSong.imageUrl)

            startActivity(intent)
        }
    }

    // 리스트 아이템용 데이터 모델
    data class Song(
        val musicId: Long,
        val title: String,
        val artist: String,
        val imageUrl: String?
    )

    // 검색 결과 리스트 리사이클러뷰에 연결하는 어댑터
    class SearchAdapter(
        private val songList: List<Song>,
        private val onItemClicked: (Song) -> Unit
    ) : RecyclerView.Adapter<SearchAdapter.SongViewHolder>() {

        // 뷰 홀더
        class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tv_song_title)
            val tvArtist: TextView = view.findViewById(R.id.tv_artist_name)
            val ivAlbumArt: ImageView = view.findViewById(R.id.iv_album_art)
        }

        // 레이아웃 생성
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false)
            return SongViewHolder(view)
        }

        // 데이터 바인딩
        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songList[position]
            holder.tvTitle.text = song.title
            holder.tvArtist.text = song.artist

            // 앨범 아트 이미지 로드
            Glide.with(holder.itemView.context)
                .load(song.imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(holder.ivAlbumArt)

            // 아이템 클릭 시 생성자에서 받은 람다 함수 실행
           holder.itemView.setOnClickListener {
                onItemClicked(song) // 클릭된 노래 정보를 밖으로 던져줌
            }
        }

        override fun getItemCount() = songList.size
    }

}