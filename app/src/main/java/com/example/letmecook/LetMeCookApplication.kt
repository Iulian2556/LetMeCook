package com.example.letmecook

import com.example.letmecook.data.AppContainer
import com.example.letmecook.data.DefaultAppContainer
import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class LetMeCookApplication : Application() {
    lateinit var container: AppContainer
    lateinit var auth: FirebaseAuth

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(context = applicationContext)
        auth = Firebase.auth
    }
}
