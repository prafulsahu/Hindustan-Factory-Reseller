package com.socialseller.hfreseller

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.socialseller.hfreseller.databinding.ActivityNoResellerBinding
import com.socialseller.hfreseller.utility.MyUtils
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NoResellerActivity : AppCompatActivity() {

    @Inject lateinit var preferenceManager: PreferenceManager
    lateinit var bind: ActivityNoResellerBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivityNoResellerBinding.inflate(layoutInflater)
        setContentView(bind.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        bind.close.setOnClickListener {
            finish()
        }
        bind.logout.setOnClickListener {
            MyUtils.showDialog(
                this,
                "Logout",
                "Do you really want to logout.",
                ::logoutAction
            )
        }

    }

    private fun logoutAction() {
        preferenceManager.logout()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}