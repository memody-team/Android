package com.guru2.memody.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.guru2.memody.R
import com.guru2.memody.databinding.ActivityMainBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val homeFragment = HomeFragment()
//    private val mapFragment = MapFragment()
    private val libraryFragment = LibraryFragment()

    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, libraryFragment, "LIBRARY")
                .hide(libraryFragment)
//                .add(R.id.fragmentContainer, mapFragment, "MAP")
//                .hide(mapFragment)
                .add(R.id.fragmentContainer, homeFragment, "HOME")
                .commit()

            activeFragment = homeFragment
            binding.bottomNav.selectedItemId = R.id.nav_home
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val target = when (item.itemId) {
                R.id.nav_home -> homeFragment
//                R.id.nav_map -> mapFragment
                R.id.nav_library -> libraryFragment
                else -> homeFragment
            }

            if (target == activeFragment) return@setOnItemSelectedListener true

            supportFragmentManager.beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit()

            activeFragment = target
            true
        }
    }
}
