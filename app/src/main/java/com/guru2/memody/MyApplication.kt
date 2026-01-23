package com.guru2.memody

import android.app.Application
import com.guru2.memody.network.RetrofitClient

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}
