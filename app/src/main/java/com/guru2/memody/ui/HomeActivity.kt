package com.guru2.memody.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.guru2.memody.R
import com.guru2.memody.databinding.ActivityMainBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 프래그먼트를 미리 변수로 잡아둡니다 (아직 생성은 안 함 = null)
    private var homeFragment: HomeFragment? = null
    private var mapFragment: MapFragment? = null
    private var libraryFragment: LibraryFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ 1. 앱 처음 켜졌을 때: 홈 프래그먼트만 생성해서 보여줌
        if (savedInstanceState == null) {
            homeFragment = HomeFragment()
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, homeFragment!!, "HOME") // replace 대신 add 사용
                .commit()
        }

        // ✅ 2. 탭 누를 때마다: show / hide 로직 실행
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    if (homeFragment == null) {
                        homeFragment = HomeFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, homeFragment!!, "HOME").commit()
                    }
                    showFragment(homeFragment!!)
                    true
                }
                R.id.nav_map -> {
                    // ★ 지도를 처음 누르는 순간에만 생성됨! (성능 최적화)
                    if (mapFragment == null) {
                        mapFragment = MapFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, mapFragment!!, "MAP").commit()
                    }
                    showFragment(mapFragment!!)
                    true
                }
                R.id.nav_library -> {
                    if (libraryFragment == null) {
                        libraryFragment = LibraryFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, libraryFragment!!, "LIBRARY").commit()
                    }
                    showFragment(libraryFragment!!)
                    true
                }
                else -> false
            }
        }
    }

    // 선택된 프래그먼트는 보여주고(show), 나머지는 숨기는(hide) 함수
    private fun showFragment(targetFragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()

        // 1. 모든 프래그먼트를 일단 숨김
        homeFragment?.let { transaction.hide(it) }
        mapFragment?.let { transaction.hide(it) }
        libraryFragment?.let { transaction.hide(it) }

        // 2. 타겟 프래그먼트만 보여줌
        transaction.show(targetFragment)
        transaction.commitAllowingStateLoss()
    }
}