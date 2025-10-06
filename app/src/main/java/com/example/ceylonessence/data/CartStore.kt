package com.example.ceylonessence.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Lightweight persistent cart using SharedPreferences + Gson.
 * Stores a list of CartItem (product + quantity).
 */
object CartStore {
    private const val PREF_NAME = "cart_prefs"
    private const val KEY_ITEMS = "cart_items"
    private val gson = Gson()

    data class CartItem(
        val product: Product,
        val qty: Int
    )

    // ---- load/save ----

    fun load(context: Context): MutableList<CartItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_ITEMS, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<CartItem>>() {}.type
            gson.fromJson<MutableList<CartItem>>(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            Log.e("CartStore", "load() error: ${e.message}")
            mutableListOf()
        }
    }

    private fun save(context: Context, items: List<CartItem>) {
        try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = gson.toJson(items)
            prefs.edit().putString(KEY_ITEMS, json).apply()
        } catch (e: Exception) {
            Log.e("CartStore", "save() error: ${e.message}")
        }
    }

    // ---- queries ----

    fun count(context: Context): Int = try {
        load(context).sumOf { it.qty }
    } catch (_: Exception) { 0 }

    fun total(context: Context): Double = try {
        load(context).sumOf { it.product.price * it.qty }
    } catch (_: Exception) { 0.0 }

    fun isInCart(context: Context, productId: String): Boolean =
        load(context).any { it.product.id == productId }

    // ---- mutations ----

    /** Add 1 (or more) to cart; if exists, increases qty. */
    fun add(context: Context, product: Product, qty: Int = 1) {
        val items = load(context)
        val idx = items.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            val current = items[idx]
            items[idx] = current.copy(qty = (current.qty + qty).coerceAtLeast(1))
        } else {
            items.add(CartItem(product, qty.coerceAtLeast(1)))
        }
        save(context, items)
    }

    /** Set quantity; if qty <= 0 removes item. */
    fun setQty(context: Context, productId: String, qty: Int) {
        val items = load(context)
        val idx = items.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            if (qty <= 0) items.removeAt(idx) else items[idx] = items[idx].copy(qty = qty)
            save(context, items)
        }
    }

    fun inc(context: Context, productId: String) {
        val items = load(context)
        val idx = items.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            items[idx] = items[idx].copy(qty = items[idx].qty + 1)
            save(context, items)
        }
    }

    fun dec(context: Context, productId: String) {
        val items = load(context)
        val idx = items.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            val newQty = items[idx].qty - 1
            if (newQty <= 0) items.removeAt(idx) else items[idx] = items[idx].copy(qty = newQty)
            save(context, items)
        }
    }

    fun remove(context: Context, productId: String) {
        val items = load(context)
        val idx = items.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            items.removeAt(idx)
            save(context, items)
        }
    }

    fun clear(context: Context) {
        save(context, emptyList())
    }
}
