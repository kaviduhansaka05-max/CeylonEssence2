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

data class ProductItemData(
    val imageResId: Int,
    val name: String,
    val price: String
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

    val productItems = listOf(
        ProductItemData(R.drawable.catogary2, "Ceylon Tea", "$12.99"),
        ProductItemData(R.drawable.catogary1, "Green Tea", "$9.49"),
        ProductItemData(R.drawable.catogary3, "Herbal Mix", "$15.00"),
        ProductItemData(R.drawable.catogary4, "Black Tea", "$10.50"),
        ProductItemData(R.drawable.catogary2, "Ceylon Tea", "$12.99"),
        ProductItemData(R.drawable.catogary1, "Green Tea", "$9.49"),

    )
}

