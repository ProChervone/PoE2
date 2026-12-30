package com.example.poe2trade

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class PoE2TradeApi(private val poeSessId: String, private val userAgent: String) {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    // 1. Поиск предметов по лиге (например, "Standard")
    fun searchItems(league: String, searchJsonPayload: String): Pair<String, List<String>>? {
        val url = "https://pathofexile2.com/api/trade2/search/poe2/$league"
        val request = Request.Builder()
            .url(url)
            .addHeader("Cookie", "POESESSID=$poeSessId")
            .addHeader("User-Agent", userAgent)
            .post(searchJsonPayload.toRequestBody(jsonType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val json = JSONObject(body)
            val queryId = json.getString("id")
            val resultArray = json.getJSONArray("result")

            val ids = mutableListOf<String>()
            for (i in 0 until minOf(10, resultArray.length())) {
                ids.add(resultArray.getString(i))
            }
            return Pair(queryId, ids)
        }
    }

    // 2. Получение цен и статов найденных лотов
    fun fetchItemDetails(queryId: String, itemIds: List<String>): String? {
        val idsString = itemIds.joinToString(",")
        val url = "https://pathofexile2.com/api/trade2/fetch/$idsString?query=$queryId"
        val request = Request.Builder()
            .url(url)
            .addHeader("Cookie", "POESESSID=$poeSessId")
            .addHeader("User-Agent", userAgent)
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            return if (response.isSuccessful) response.body?.string() else null
        }
    }
}
