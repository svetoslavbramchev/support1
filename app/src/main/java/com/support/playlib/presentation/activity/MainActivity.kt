package com.support.playlib.presentation.activity

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.isVisible
import androidx.navigation.NavOptions
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.support.play.module.buildora.SessionLibManager
import com.support.playlib.R
import com.support.playlib.databinding.ActivityMainBinding
import com.support.playlib.persistentcache.LocaleHelper
import com.support.playlib.manager.SessionLibInitializer
import com.support.playlib.toolkit.handleVisualOverlaps

class MainActivity : AppCompatActivity() {
    private var mBinding: ActivityMainBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT)
        )
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding?.root)
        mBinding?.viewBottom?.handleVisualOverlaps(marginInsteadOfPadding = true, Gravity.BOTTOM)
        setBottomNavigation()
        SessionLibInitializer.init(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        SessionLibManager.onNewIntent(intent)
    }

    override fun attachBaseContext(base: Context?) {
        base?.let { super.attachBaseContext(LocaleHelper.onAttach(it)) }
    }

    private val visibleBottomNavDestinations = setOf(
        R.id.navHome,
        R.id.navOffers,
        R.id.navReferral,
        R.id.navWithdraw,
        R.id.navProfile
    )

    private fun setBottomNavigation() {
        setSupportActionBar(Toolbar(this))
        val navController = findNavController(R.id.fragmentContainerView)
        /* val navInflater = navController.navInflater
         val graph = navInflater.inflate(R.navigation.bottom_menu_nav_graph)

         val isSoftRestart = intent.getBooleanExtra("isSoftRestart", false)
         val startDestination = if (isSoftRestart) R.id.navHome else R.id.landingFragment
         graph.setStartDestination(startDestination)
         navController.graph = graph*/
        navController.addOnDestinationChangedListener { controller, destination, arguments ->
            mBinding?.ivHome?.isSelected = destination.id == R.id.navHome
            mBinding?.ivHome?.isVisible = destination.id in visibleBottomNavDestinations
            mBinding?.bottomMenu?.isVisible = destination.id in visibleBottomNavDestinations
        }
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.navHome, R.id.navWithdraw, R.id.navOffers, R.id.navReferral, R.id.navProfile)
        )
        mBinding?.bottomMenu?.setOnApplyWindowInsetsListener(null)
        mBinding?.bottomMenu?.setupWithNavController(navController)
        setupActionBarWithNavController(navController, appBarConfiguration)
        mBinding?.bottomMenu?.setOnItemSelectedListener { item ->
            //NavigationUI.onNavDestinationSelected(item, navController)

            val builder = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(R.id.navHome, inclusive = false, saveState = true)
            val options = builder.build()

            navController.navigate(item.itemId, null, options)

            return@setOnItemSelectedListener true
        }
        mBinding?.ivHome?.setOnClickListener {
            mBinding?.bottomMenu?.selectedItemId = R.id.navHome
        }
    }

    fun changeTab(id: Int) {
        mBinding?.bottomMenu?.selectedItemId = id
    }

    companion object {
        var isDebuggerOptionAvailable = false
        var isDownloadFeatureAvailable = false
        var isFacebookLoginFeatureAvailable = false
        var isYoutubeRewardFeatureAvailable = false
    }
}