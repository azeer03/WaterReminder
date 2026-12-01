package com.waterreminder.app.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.waterreminder.app.R
import com.waterreminder.app.data.PrefsManager

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val next = if (PrefsManager(this).onboardingDone) MainActivity::class.java
            else OnboardingActivity::class.java
            startActivity(Intent(this, next))
            finish()
        }, 1800)
    }
}
