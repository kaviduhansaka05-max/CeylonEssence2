package com.example.ceylonessence.data.orderstore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.orderDataStore by preferencesDataStore("order_store")

data class Order(
    val orderId: String,
    val items: List<String>,
    val total: Double,
    val address: String,
    val date: String
)

class OrderStore(private val context: Context) {

    companion object {
        private val ORDERS = stringPreferencesKey("orders_json")
    }

    private val gson = Gson()

    suspend fun saveOrder(order: Order) {
        context.orderDataStore.edit { prefs ->
            val existing = prefs[ORDERS]?.let {
                gson.fromJson(it, object : TypeToken<MutableList<Order>>() {}.type)
            } ?: mutableListOf<Order>()
            existing.add(order)
            prefs[ORDERS] = gson.toJson(existing)
        }
    }

    fun getOrders(): Flow<List<Order>> = context.orderDataStore.data.map { prefs ->
        prefs[ORDERS]?.let {
            gson.fromJson(it, object : TypeToken<List<Order>>() {}.type)
        } ?: emptyList()
    }
}
