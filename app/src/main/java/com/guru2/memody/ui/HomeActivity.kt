package com.guru2.memody.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.guru2.memody.R
import com.guru2.memody.databinding.ActivityMainBinding
import com.guru2.memody.library.LibraryFragment
import com.guru2.memody.model.RecordPinResponseDto
import com.guru2.memody.record.MapFragment

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var homeFragment: HomeFragment? = null
    private var mapFragment: MapFragment? = null
    private var libraryFragment: LibraryFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // 최초 홈 화면

        if (savedInstanceState == null) {
            homeFragment = HomeFragment()
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, homeFragment!!, "HOME") // replace 대신 add 사용
                .commit()
        }


        // 바텀 네비 → replace만 사용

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
        handlePinIntent(intent)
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // 새로운 인텐트로 교체
        handlePinIntent(intent)
    }

    private fun handlePinIntent(intent: Intent?) {
        val pinData = intent?.getSerializableExtra("recordedPin") as? RecordPinResponseDto

        if (pinData != null) {
            // 1. 강제로 '지도' 탭으로 이동 (이것만 하면 됩니다)
            binding.bottomNav.selectedItemId = R.id.nav_map

            // 3. 중복 실행 방지
            intent.removeExtra("recordedPin")
        }
    }


}