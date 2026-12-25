package com.support.play.module.director

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkerParameters
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.forceRestart
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

internal class SessionLibAppRestartWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = coroutineScope {
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true && SessionLibManager.getLocalCacheHelper()?.isAppRestarting == false) {
            printLog("RestartWorker", "Worker:Triggered restart job")
            SessionLibManager.getLocalCacheHelper()?.isAppRestarting = true
            MainScope().launch {
                delay(100)
                applicationContext.forceRestart()
            }
            return@coroutineScope Result.success()
        } else {
            printLog("RestartWorker", "Worker:Triggered previously failed success result")
            return@coroutineScope Result.success()
        }
    }


    companion object {
        const val TAG = "AppRestartWorker"
        private var DURATION = SessionLibManager.baseAppAppRestartDuration
        fun buildRequest(): PeriodicWorkRequest {
            val constraints =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            return PeriodicWorkRequest.Builder(
                SessionLibAppRestartWorker::class.java,
                DURATION,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setInitialDelay(DURATION, TimeUnit.MINUTES)
                .addTag(TAG)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, DURATION, TimeUnit.MINUTES).build()
        }
    }
}