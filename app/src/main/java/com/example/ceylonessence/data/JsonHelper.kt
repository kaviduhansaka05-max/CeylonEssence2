package com.example.ceylonessence.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object JsonHelper {
    fun loadProducts(context: Context): List<ProductItemData> {
        val jsonString = context.assets.open("productItems.json")
            .bufferedReader()
            .use { it.readText() }

        val listType = object : TypeToken<List<ProductItemData>>() {}.type
        val productList: List<ProductItemData> = Gson().fromJson(jsonString, listType)

        return productList.map { product ->
            val resId = context.resources.getIdentifier(
                product.image,   // e.g., "catogary1"
                "drawable",
                context.packageName
            )
            product.copy(imageResId = resId)
        }
    }
}
