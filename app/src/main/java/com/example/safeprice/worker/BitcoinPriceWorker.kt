package com.example.safeprice.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.safeprice.domain.usecase.GetBitcoinPriceUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class BitcoinPriceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val getBitcoinPriceUseCase: GetBitcoinPriceUseCase
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val TAG = "BitcoinPriceWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔄 BitcoinPriceWorker started - fetching latest price")
            
            val result = getBitcoinPriceUseCase()
            
            if (result.isSuccess) {
                val price = result.getOrNull()
                Log.d(TAG, "BitcoinPriceWorker completed successfully - Price: $${price?.price}")
                Result.success()
            } else {
                val error = result.exceptionOrNull()
                Log.e(TAG, "BitcoinPriceWorker failed: ${error?.message}", error)
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "BitcoinPriceWorker crashed: ${e.message}", e)
            Result.failure()
        }
    }
} 