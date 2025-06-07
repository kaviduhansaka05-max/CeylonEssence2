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
        CarouselItem(imageResId = R.drawable.homebanner, ),
        CarouselItem(imageResId = R.drawable.carosalimage2, ),
        CarouselItem(imageResId = R.drawable.carosalimage3, )
    )
}
