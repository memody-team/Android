package com.guru2.memody.ui

import com.guru2.memody.ui.MapFragment
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.guru2.memody.R
import com.guru2.memody.databinding.ActivityMainBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ 최초 홈 화면
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()

            binding.bottomNav.selectedItemId = R.id.nav_home
        }

        // ✅ 바텀 네비 → replace만 사용
        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_map -> MapFragment()
                R.id.nav_library -> LibraryFragment()
                else -> HomeFragment()
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()

            true
        }
    }
}
