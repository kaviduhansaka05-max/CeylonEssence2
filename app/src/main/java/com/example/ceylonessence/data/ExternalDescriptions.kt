package com.example.ceylonessence.data

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class ExternalInfo(
    val ingredients: List<String> = emptyList(),
    val usage: String? = null,
    val benefits: String? = null
)

object ExternalDescriptions {
    private const val JSON_URL =
        "https://raw.githubusercontent.com/kaviduhansaka05-max/ceylonessence-json/main/extra_descriptions.json"

    suspend fun fetch(): ExternalInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = URL(JSON_URL).openConnection() as HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.requestMethod = "GET"
            if (conn.responseCode != 200) {
                Log.e("ExternalDescriptions", "HTTP error ${conn.responseCode}")
                return@withContext null
            }
            val json = conn.inputStream.bufferedReader().use { it.readText() }
            Gson().fromJson(json, ExternalInfo::class.java)
        } catch (e: Exception) {
            Log.e("ExternalDescriptions", "Error: ${e.message}")
            null
        }
    }
}
