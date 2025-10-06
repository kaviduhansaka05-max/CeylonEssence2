package com.example.ceylonessence.data

import com.example.ceylonessence.R

data class SplashItem(
    val imageResId: Int,
    val titleResId: Int,
    val descriptionResId: Int,
    val description: String? = null
)

data class CarouselItem(
    val videoUrl: String,
    val description: String? = null
)

data class ProductItemData(
    val image: String,
    val name: String,
    val price: String,
    val imageResId: Int = 0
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
        CarouselItem(videoUrl = "android.resource://com.example.ceylonessence/raw/carosal1"),
        CarouselItem(videoUrl = "android.resource://com.example.ceylonessence/raw/carosal2"),
        CarouselItem(videoUrl = "android.resource://com.example.ceylonessence/raw/carosal3")
    )
}

