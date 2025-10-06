package com.example.ceylonessence.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.ceylonessence.data.OfflineProducts
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.toDomain
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * ProductRepository handles both remote and local data sources.
 * It can read data from:
 *  1. Remote API (if internet is available)
 *  2. SharedPreferences cache (if previously fetched data exists)
 *  3. Local assets JSON (fallback mode when offline)
 *
 * It can write data into SharedPreferences (local cache).
 */
class ProductRepository(
    private val api: ApiService,
    private val context: Context
) {
    private val prefs = context.getSharedPreferences("ceylon_essence_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Check if internet connection is available
    private fun isInternetAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    /**
     * Returns the full product list.
     * Priority:
     *  1. Online API (and caches result locally)
     *  2. SharedPreferences cache
     *  3. Offline JSON (from assets)
     */
    suspend fun list(): List<Product> {
        return try {
            if (isInternetAvailable()) {
                Log.d("ProductRepo", "Online: Fetching from API")
                val products = api.getProducts().data.map { it.toDomain() }

                // Write fetched products into local data source (cache)
                val json = gson.toJson(products)
                prefs.edit().putString("cached_products", json).apply()

                products
            } else {
                Log.d("ProductRepo", "Offline: Loading from cache or JSON")
                loadFromCache() ?: OfflineProducts.load(context)
            }
        } catch (e: Exception) {
            Log.e("ProductRepo", "Error loading products: ${e.message}")
            loadFromCache() ?: OfflineProducts.load(context)
        }
    }

    /**
     * Returns a single product.
     * If API fails, it tries the local cache or offline JSON.
     */
    suspend fun one(id: String): Product = try {
        api.getProduct(id).toDomain()
    } catch (e: Exception) {
        loadFromCache()?.find { it.id == id } ?: OfflineProducts.load(context).find { it.id == id }
        ?: throw e
    }

    /**
     * Returns top sellers.
     * Uses the same caching and offline logic as list().
     */
    suspend fun topSellers(): List<Product> {
        return try {
            if (isInternetAvailable()) {
                Log.d("ProductRepo", "Online: Fetching top sellers")
                val products = api.getTopSellers().data.map { it.toDomain() }

                // Save result to local data source
                val json = gson.toJson(products)
                prefs.edit().putString("cached_products", json).apply()

                products
            } else {
                Log.d("ProductRepo", "Offline: Loading top sellers from cache or JSON")
                loadFromCache() ?: OfflineProducts.load(context)
            }
        } catch (e: Exception) {
            Log.e("ProductRepo", "Error loading top sellers: ${e.message}")
            loadFromCache() ?: OfflineProducts.load(context)
        }
    }

    /**
     * Loads previously saved JSON string from SharedPreferences.
     * Converts it back into a list of Product objects.
     */
    private fun loadFromCache(): List<Product>? {
        val json = prefs.getString("cached_products", null) ?: return null
        val type = object : TypeToken<List<Product>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Cache corrupted or empty: ${e.message}")
            null
        }
    }
}
