package com.support.play.module.toolkit

import android.content.Context
import android.content.Intent
import android.util.Log

internal object SessionLibPackageManagerUtil {

    private var previousApps: Set<String> = emptySet()

    fun init(context: Context) {
        previousApps = fetchLaunchableApps(context)
        Log.d("PackageManagerUtil", "Initialized with apps: $previousApps")
    }

    private fun fetchLaunchableApps(context: Context): Set<String> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return packageManager.queryIntentActivities(intent, 0).map { it.activityInfo.packageName }
            .toSet()
    }

    fun isNewAppInstalled(context: Context): Pair<Boolean, List<String>> {
        val currentApps = fetchLaunchableApps(context).toSet()
        if (currentApps.size < getInstalledApps().size) {
            previousApps = currentApps
        }

        val newApps = currentApps - getInstalledApps()

        return Pair(newApps.isNotEmpty(), newApps.toList()).also {
            if (it.first) {
                Log.d("PackageManagerUtil", "New apps installed: ${it.second}")
            }
        }
    }

    fun isAlreadyAppInstalled(context: Context, applicationId: String): Boolean {
        val currentApps = fetchLaunchableApps(context)

        return currentApps.any { it == applicationId }
    }

    private fun getInstalledApps(): Set<String> = previousApps
}
