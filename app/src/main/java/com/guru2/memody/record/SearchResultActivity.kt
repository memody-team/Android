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
import com.guru2.memody.R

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

        val dummyList = ArrayList<Song>()
        repeat(7) {
            dummyList.add(Song("with the IE (way up)", "제니"))
        }

        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = SearchAdapter(dummyList)

        btnBack.setOnClickListener {
            finish()
        }

        btnClear.setOnClickListener {
            etSearch.text.clear()
            finish()
        }
    }

    data class Song(
        val title: String,
        val artist: String
    )

    class SearchAdapter(private val songList: List<Song>) : RecyclerView.Adapter<SearchAdapter.SongViewHolder>() {

        class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tv_song_title)
            val tvArtist: TextView = view.findViewById(R.id.tv_artist_name)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false)
            return SongViewHolder(view)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songList[position]
            holder.tvTitle.text = song.title
            holder.tvArtist.text = song.artist
        }

        override fun getItemCount() = songList.size
    }
}