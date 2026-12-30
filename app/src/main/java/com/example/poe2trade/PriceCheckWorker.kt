package com.example.poe2trade

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class PriceCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sessId = inputData.getString("POESESSID") ?: return Result.failure()
        val userAgent = inputData.getString("USER_AGENT") ?: return Result.failure()
        val searchPayload = inputData.getString("QUERY_JSON") ?: return Result.failure()
        val maxPrice = inputData.getDouble("MAX_PRICE", 9999.0)

        val api = PoE2TradeApi(sessId, userAgent)
        val searchRes = api.searchItems("Standard", searchPayload) ?: return Result.retry()
        val detailsJson = api.fetchItemDetails(searchRes.first, searchRes.second) ?: return Result.retry()

        // TODO: Распарсить detailsJson -> найти минимальную цену (listing.price.amount)
        // Если цена <= maxPrice -> вызвать NotificationManagerCompat.notify(...)

        return Result.success()
    }
}
