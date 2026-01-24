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

        val musicList = intent.getParcelableArrayListExtra<MusicListResponseDto>("SEARCH_RESULT") ?: emptyList()

        val songList = musicList.map {
            Song(
                musicId = it.musicId,
                title = it.name,
                artist = it.artist,
                imageUrl = it.thumbnailUrl
            )
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnClear.setOnClickListener {
            finish()
        }

        rvSearchResults.layoutManager = LinearLayoutManager(this)

        rvSearchResults.adapter = SearchAdapter(songList) { selectedSong ->

            val intent = Intent(this, MusicPinActivity::class.java)

            intent.putExtra("MUSIC_ID", selectedSong.musicId)
            intent.putExtra("SONG_TITLE", selectedSong.title)
            intent.putExtra("SONG_ARTIST", selectedSong.artist)
            intent.putExtra("SONG_IMAGE", selectedSong.imageUrl)

            startActivity(intent)
        }
    }

    data class Song(
        val musicId: Long,
        val title: String,
        val artist: String,
        val imageUrl: String?
    )

    class SearchAdapter(
        private val songList: List<Song>,
        private val onItemClicked: (Song) -> Unit
    ) : RecyclerView.Adapter<SearchAdapter.SongViewHolder>() {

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
                .centerCrop()
                .into(holder.ivAlbumArt)

           holder.itemView.setOnClickListener {
                onItemClicked(song) // 클릭된 노래 정보를 밖으로 던져줌
            }
        }

        override fun getItemCount() = songList.size
    }

}