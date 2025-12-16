package com.dcl.accessapp

import android.app.Application
import com.dcl.accessapp.data.remote.RetrofitClient

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}
