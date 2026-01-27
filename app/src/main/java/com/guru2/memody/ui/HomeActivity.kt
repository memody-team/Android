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

    // ViewBinding
    private lateinit var binding: ActivityMainBinding

    // 바텀 네비에서 사용하는 프래그먼트들
    private var homeFragment: HomeFragment? = null
    private var mapFragment: MapFragment? = null
    private var libraryFragment: LibraryFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ViewBinding 초기화
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 앱 최초 실행 시 홈 프래그먼트 표시
        if (savedInstanceState == null) {
            homeFragment = HomeFragment()
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, homeFragment!!, "HOME")
                .commit()
        }

        // 바텀 네비게이션 아이템 선택 처리
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {

                // 홈 탭
                R.id.nav_home -> {
                    if (homeFragment == null) {
                        homeFragment = HomeFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, homeFragment!!, "HOME")
                            .commit()
                    }
                    showFragment(homeFragment!!)
                    true
                }

                // 지도 탭
                R.id.nav_map -> {
                    if (mapFragment == null) {
                        mapFragment = MapFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, mapFragment!!, "MAP")
                            .commit()
                    }
                    showFragment(mapFragment!!)
                    true
                }

                // 라이브러리 탭
                R.id.nav_library -> {
                    if (libraryFragment == null) {
                        libraryFragment = LibraryFragment()
                        supportFragmentManager.beginTransaction()
                            .add(R.id.fragmentContainer, libraryFragment!!, "LIBRARY")
                            .commit()
                    }
                    showFragment(libraryFragment!!)
                    true
                }

                else -> false
            }
        }

        // 인텐트로 전달된 핀 데이터 처리
        handlePinIntent(intent)
    }

    // 선택된 프래그먼트만 보여주고 나머지 프래그먼트는 모두 숨기는 함수
    private fun showFragment(targetFragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()

        // 모든 프래그먼트를 일단 hide
        homeFragment?.let { transaction.hide(it) }
        mapFragment?.let { transaction.hide(it) }
        libraryFragment?.let { transaction.hide(it) }

        // 선택된 프래그먼트만 show
        transaction.show(targetFragment)
        transaction.commitAllowingStateLoss()
    }

    // 이미 실행 중인 Activity에 새로운 Intent가 전달될 때 호출
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // 현재 Activity의 Intent 교체
        handlePinIntent(intent)
    }

    // 핀 저장 후 전달된 Intent 처리 recordedPin 이 있으면 지도 탭으로 이동
    private fun handlePinIntent(intent: Intent?) {
        val pinData =
            intent?.getSerializableExtra("recordedPin") as? RecordPinResponseDto

        if (pinData != null) {
            // 바텀 네비를 지도 탭으로 강제 이동
            binding.bottomNav.selectedItemId = R.id.nav_map

            // 중복 실행 방지를 위해 extra 제거
            intent.removeExtra("recordedPin")
        }
    }
}
