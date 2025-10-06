package com.example.ceylonessence.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * OfflineProducts reads a local JSON file (assets/productItems.json)
 * and converts it into a list of Product objects.
 *
 * Used when no internet and no cache are available.
 */
object OfflineProducts {

    // Represents one raw JSON object before mapping to Product
    private data class RawItem(
        val image: String,
        val name: String,
        val price: String,
        val description: String? = null,
        @SerializedName("category") val category: String? = null
    )

    fun load(context: Context): List<Product> = runCatching {
        // Read local JSON file from assets folder
        val json = context.assets.open("productItems.json")
            .bufferedReader().use { it.readText() }

        // Convert JSON into an array of RawItem objects
        val arr = Gson().fromJson(json, Array<RawItem>::class.java).toList()

        // Map each RawItem into a proper Product model
        arr.mapIndexed { index, r ->
            val id = "offline-${index + 1}"

            // Clean currency symbols and convert price into double
            val priceNum = r.price
                .replace(Regex("[^0-9.,]"), "")
                .replace(",", "")
                .toDoubleOrNull() ?: 0.0

            // Try to find drawable resource by name
            val drawableId = context.resources.getIdentifier(
                r.image, "drawable", context.packageName
            )

            // Prepare local reference format
            val localRef = when {
                drawableId != 0 -> "res://$drawableId"
                r.image.isNotBlank() -> "res:${r.image}"
                else -> null
            }

            Product(
                id = id,
                name = r.name,
                price = priceNum,
                image_url = localRef,
                description = r.description,
                category = r.category
            )
        }
    }.getOrElse {
        emptyList()
    }
}
