package com.example.ceylonessence.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object WishlistStore {
    private const val PREF_NAME = "wishlist_prefs"
    private const val KEY_ITEMS = "wishlist_items"
    private val gson = Gson()

    // ✅ Load wishlist
    fun load(context: Context): List<Product> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Product>>() {}.type
            gson.fromJson<List<Product>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e("WishlistStore", "Error loading wishlist: ${e.message}")
            emptyList()
        }
    }

    // ✅ Save wishlist
    fun save(context: Context, list: List<Product>) {
        try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = gson.toJson(list)
            prefs.edit().putString(KEY_ITEMS, json).apply()
        } catch (e: Exception) {
            Log.e("WishlistStore", "Error saving wishlist: ${e.message}")
        }
    }

    // ✅ Check if product is already in wishlist
    fun isInWishlist(context: Context, id: String): Boolean {
        return try {
            load(context).any { it.id == id }
        } catch (e: Exception) {
            false
        }
    }

    // ✅ Add/Remove (toggle)
    fun toggle(context: Context, product: Product): Boolean {
        return try {
            val current = load(context).toMutableList()
            val existing = current.find { it.id == product.id }
            if (existing != null) {
                current.remove(existing)
                save(context, current)
                false
            } else {
                current.add(product)
                save(context, current)
                true
            }
        } catch (e: Exception) {
            Log.e("WishlistStore", "Toggle crash: ${e.message}")
            false
        }
    }
}
