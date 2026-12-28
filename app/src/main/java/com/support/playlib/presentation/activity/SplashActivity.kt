package com.support.playlib.presentation.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.support.playlib.databinding.ActivityLandingBinding
import com.support.playlib.persistentcache.LanguageManager
import com.support.playlib.screenlogic.AccountViewModel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    private val userViewModel: AccountViewModel by viewModels()
    private lateinit var mBinding: ActivityLandingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        getUserInformation()
    }

    override fun attachBaseContext(base: Context?) {
        base?.let { super.attachBaseContext(LanguageManager.onAttach(it)) }
    }

    private fun getUserInformation() {
        userViewModel.versionCheck(onError = {
            MainScope().launch {
                mBinding.loadingIndicator.hide()
                Toast.makeText(this@SplashActivity, "Failed to fetch user", Toast.LENGTH_SHORT)
                    .show()
            }
        }, onProgressComplete = {
            MainScope().launch {
                mBinding.loadingIndicator.hide()
                goToHome()
            }
        })
    }

    private fun goToHome() {
        lifecycleScope.launch { launchHome() }
    }

    private fun launchHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        this.finish()
    }
}