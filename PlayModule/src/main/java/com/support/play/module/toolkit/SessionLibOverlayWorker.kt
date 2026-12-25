package com.support.play.module.toolkit

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewManager
import com.support.play.module.toolkit.SessionLibViewUtil.printLog

internal class SessionLibOverlayWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {
    override fun doWork(): Result {
        printLog("OverlayWorker", "Running fallback logic in WorkManager")
        try {
            /*val serviceIntent = Intent(applicationContext, SessionLibOverlayService::class.java)
            serviceIntent.action = SessionLibAdvanceBaseFloatingViewService.ACTION_SHOW_OVERLAY_VIEW

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                applicationContext.startForegroundService(serviceIntent)
            } else {
                applicationContext.startService(serviceIntent)
            }*/
            SessionLibFloatingViewManager().build(applicationContext)
            return Result.success()
        } catch (e: Exception) {
            printLog("OverlayWorker", "Failed to start service: ${e.message}")
            return Result.failure()
        }
    }
}