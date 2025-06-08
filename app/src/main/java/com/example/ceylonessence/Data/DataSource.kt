package com.example.ceylonessence.Data

import com.example.ceylonessence.R

data class SplashItem(
    val imageResId: Int,
    val titleResId: Int,
    val descriptionResId: Int,
    val description: String? = null
)

data class CarouselItem(
    val imageResId: Int,
    val description: String? = null
)

data class ProductItemData( // ⬅️ New data class for products
    val imageResId: Int
)

object DataSource {
    val splashItems = listOf(
        SplashItem(
            imageResId = R.drawable.imagesplashscreen1,
            titleResId = R.string.splash_title_1,
            descriptionResId = R.string.splash_desc_1
        ),
        SplashItem(
            imageResId = R.drawable.imagesplashscreen2,
            titleResId = R.string.splash_title_2,
            descriptionResId = R.string.splash_desc_2
        ),
        SplashItem(
            imageResId = R.drawable.imagesplashscreen3,
            titleResId = R.string.splash_title_3,
            descriptionResId = R.string.splash_desc_3
        )
    )

    val carouselItems = listOf(
        CarouselItem(imageResId = R.drawable.homebanner),
        CarouselItem(imageResId = R.drawable.carosalimage2),
        CarouselItem(imageResId = R.drawable.carosalimage3)
    )

    val productItems = listOf( // ⬅️ Products data list
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1),
        ProductItemData(imageResId = R.drawable.hotseller1)
    )
}
