package com.example.safeprice.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "WorkManagerScheduler"
        const val WORK_NAME = "bitcoin_price_worker"
    }
    
    fun scheduleBitcoinPriceWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            // .setRequiresBatteryNotLow(true) // Removed for more frequent updates
            .build()
        
        val periodicWorkRequest = PeriodicWorkRequestBuilder<BitcoinPriceWorker>(
            15, TimeUnit.MINUTES // Run every 15 minutes
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .addTag("bitcoin_price")
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Keep existing work if already scheduled
            periodicWorkRequest
        )
        
        Log.d(TAG, "📅 Scheduled periodic Bitcoin price work every 15 minutes")
        
        // Monitor the work status
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkLiveData(WORK_NAME)
            .observeForever { workInfos ->
                workInfos?.forEach { workInfo ->
                    Log.d(TAG, "📊 Work status: ${workInfo.state} - ID: ${workInfo.id}")
                    when (workInfo.state) {
                        WorkInfo.State.ENQUEUED -> Log.d(TAG, "⏳ Work enqueued and waiting")
                        WorkInfo.State.RUNNING -> Log.d(TAG, "🔄 Work is currently running")
                        WorkInfo.State.SUCCEEDED -> Log.d(TAG, "✅ Work completed successfully")
                        WorkInfo.State.FAILED -> Log.e(TAG, "❌ Work failed: ${workInfo.outputData}")
                        WorkInfo.State.BLOCKED -> Log.w(TAG, "🚫 Work is blocked")
                        WorkInfo.State.CANCELLED -> Log.w(TAG, "🚫 Work was cancelled")
                    }
                }
            }
    }
    
    // For testing: Schedule one-time work that can run more frequently
    fun scheduleOneTimeBitcoinWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val oneTimeWorkRequest = OneTimeWorkRequestBuilder<BitcoinPriceWorker>()
            .setConstraints(constraints)
            .addTag("bitcoin_price_test")
            .build()
        
        WorkManager.getInstance(context).enqueue(oneTimeWorkRequest)
        Log.d(TAG, "Scheduled one-time Bitcoin price work for testing")
    }
    
    fun cancelBitcoinPriceWork() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        Log.d(TAG, "Cancelled Bitcoin price work")
    }
    
    fun getWorkStatus() {
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkLiveData(WORK_NAME)
            .observeForever { workInfos ->
                Log.d(TAG, " Current work status:")
                workInfos?.forEach { workInfo ->
                    Log.d(TAG, "  - State: ${workInfo.state}")
                    Log.d(TAG, "  - ID: ${workInfo.id}")
                    Log.d(TAG, "  - Tags: ${workInfo.tags}")
                    Log.d(TAG, "  - Run attempt count: ${workInfo.runAttemptCount}")
                }
            }
    }
} 