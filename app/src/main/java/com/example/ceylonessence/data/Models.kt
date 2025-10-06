package com.example.ceylonessence.data

// ---------------- Domain ----------------
data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val image_url: String? = null,
    val description: String? = null,
    val category: String? = null
)

// ------------- Admin Products API (/api/v1/products) -------------
data class ProductDto(
    val id: String,
    val name: String,
    val price: Double,
    val image: String? = null,
    val description: String? = null,
    val category: String? = null
)

data class ProductListRes(val data: List<ProductDto>)

fun ProductDto.toDomain() = Product(
    id = id,
    name = name,
    price = price,
    image_url = image?.let { s ->
        val t = s.trim()
        if (t.isEmpty()) null
        else if (t.startsWith("data:image")) t
        else "data:image/jpeg;base64,$t"
    },
    description = description,
    category = category
)

// ------------- Top Sellers API (/api/top-sellers) -------------
data class TopSellersRes(val data: List<TopSellerDto>)

data class TopSellerDto(
    val id: String,
    val name: String? = null,
    val price: Double? = null,
    val category: String? = null,
    val image_url: String? = null
)

fun TopSellerDto.toDomain() = Product(
    id = id,
    name = name ?: "Unknown",
    price = price ?: 0.0,
    image_url = image_url,
    description = null,
    category = category
)
