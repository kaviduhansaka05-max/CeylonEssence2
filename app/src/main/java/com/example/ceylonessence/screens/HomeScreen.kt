package com.example.ceylonessence.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.R
import com.example.ceylonessence.data.DataSource
import com.example.ceylonessence.data.OfflineProducts
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.remote.ProductRepository
import com.example.ceylonessence.di.LocalApi
import com.example.ceylonessence.viewmodels.AuthState
import com.example.ceylonessence.viewmodels.HomeVMFactory
import com.example.ceylonessence.viewmodels.HomeViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

private val FEATURED_CARD_WIDTH = 236.dp
private val FEATURED_CARD_HEIGHT = 260.dp
private const val FEATURED_MAX_SCALE = 1.32f
private const val FEATURED_MIN_SCALE = 0.94f

@Composable
fun HomeScreen(navController: NavHostController, state: AuthState) {
    val name = state.user?.name?.takeIf { it.isNotBlank() } ?: "there"
    val api = LocalApi.current
    val ctx = LocalContext.current
    val offline = remember { OfflineProducts.load(ctx).take(8) }

    val vm: HomeViewModel? = api?.let {
        viewModel(factory = HomeVMFactory(ProductRepository(it, ctx)))
    }

    val hot = vm?.state?.collectAsState()?.value
    LaunchedEffect(vm != null) { if (vm != null) vm.loadFeatured() }

    val featured: List<Product> = when {
        hot == null || hot.isLoading -> emptyList()
        hot.featured.isNotEmpty() -> hot.featured
        else -> offline
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        // 🌄 Landscape Layout: video left, scrollable content right
        Row(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Left side: fixed video
            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                HomeVideoBanner()
            }

            // Right side: scrollable column
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column {
                    Text("Discover", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Welcome, $name",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SectionTitle("Categories", onSeeAll = { navController.navigate(AppScreen.product.name) })
                CategoryIconRow(onClick = { navController.navigate(AppScreen.product.name) })

                if (hot?.error != null && featured.isEmpty()) {
                    AssistChip(onClick = {}, label = { Text("Showing offline products: ${hot.error}") })
                }

                SectionTitle("Hot Sellers")
                when {
                    hot == null || hot.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    featured.isNotEmpty() -> {
                        FeaturedCarousel(
                            items = featured,
                            onView = { p ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("productId", p.id)
                                navController.navigate(AppScreen.productdescription.name)
                            }
                        )
                    }
                }

                SectionTitle("Quick Actions")
                QuickActionsRow(
                    onProducts = { navController.navigate(AppScreen.product.name) },
                    onCart = { navController.navigate(AppScreen.cart.name) },
                    onAccount = { navController.navigate(AppScreen.account.name) }
                )
            }
        }
    } else {
        // 📱 Portrait Layout (same as before)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                Text("Discover", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Welcome, $name",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HomeVideoBanner()

            SectionTitle("Categories", onSeeAll = { navController.navigate(AppScreen.product.name) })
            CategoryIconRow(onClick = { navController.navigate(AppScreen.product.name) })

            if (hot?.error != null && featured.isEmpty()) {
                AssistChip(onClick = {}, label = { Text("Showing offline products: ${hot.error}") })
            }

            SectionTitle("Hot Sellers")
            when {
                hot == null || hot.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                featured.isNotEmpty() -> {
                    FeaturedCarousel(
                        items = featured,
                        onView = { p ->
                            navController.currentBackStackEntry?.savedStateHandle?.set("productId", p.id)
                            navController.navigate(AppScreen.productdescription.name)
                        }
                    )
                }
            }

            SectionTitle("Quick Actions")
            QuickActionsRow(
                onProducts = { navController.navigate(AppScreen.product.name) },
                onCart = { navController.navigate(AppScreen.cart.name) },
                onAccount = { navController.navigate(AppScreen.account.name) }
            )
        }
    }
}

/* ---------------- 🎥 VIDEO HERO BANNER ---------------- */
@Composable
private fun HomeVideoBanner() {
    val context = LocalContext.current
    val videos = remember { DataSource.carouselItems }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            videos.forEach { video ->
                val mediaItem = MediaItem.fromUri(Uri.parse(video.videoUrl))
                addMediaItem(mediaItem)
            }
            prepare()
            playWhenReady = true
            volume = 0f
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
        }
    }

    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            }
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(28.dp)
        ) {
            Text(
                text = "Natural Radiance Awaits 🌿",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Experience rejuvenation with every drop.",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {},
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.25f),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) { Text("Shop Now") }
        }
    }
}

/* ---------------- CATEGORY ICONS ---------------- */
@Composable
private fun CategoryIconRow(onClick: (String) -> Unit) {
    val categories = listOf(
        Pair("Cosmetics", R.drawable.catogary1),
        Pair("Perfume", R.drawable.catogary2),
        Pair("Skincare", R.drawable.catogary4),
        Pair("Tea", R.drawable.catogary5),
        Pair("Hair", R.drawable.catogary1)
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(horizontal = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categories) { (label, iconRes) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onClick(label) }
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF8BBD0).copy(alpha = 0.3f),
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape),
                    tonalElevation = 2.dp
                ) {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = label,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
        }
    }
}

/* ---------------- FEATURED CAROUSEL ---------------- */
@Composable
private fun FeaturedCarousel(items: List<Product>, onView: (Product) -> Unit) {
    val state = rememberLazyListState()
    var listSize by remember { mutableStateOf(IntSize.Zero) }

    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height((FEATURED_CARD_HEIGHT * FEATURED_MAX_SCALE) + 16.dp)
            .onGloballyPositioned { listSize = it.size }
    ) {
        itemsIndexed(items) { index, product ->
            val scale = remember(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset, listSize) {
                derivedStateOf {
                    scalingForItem(
                        index, state,
                        listSize.width.takeIf { it > 0 } ?: 1,
                        FEATURED_CARD_WIDTH,
                        FEATURED_MIN_SCALE,
                        FEATURED_MAX_SCALE
                    )
                }
            }.value
            Box(
                modifier = Modifier
                    .width(FEATURED_CARD_WIDTH * FEATURED_MAX_SCALE)
                    .height(FEATURED_CARD_HEIGHT * FEATURED_MAX_SCALE),
                contentAlignment = Alignment.Center
            ) {
                StyledProductCard(product, scale, onView)
            }
        }
    }
}

/* ---------------- PRODUCT CARD STYLE ---------------- */
@Composable
private fun StyledProductCard(product: Product, scale: Float, onView: (Product) -> Unit) {
    ElevatedCard(
        onClick = { onView(product) },
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(200.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF1E1B1F))
    ) {
        Column {
            ProductImage(
                raw = product.image_url,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )

            Column(Modifier.padding(12.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Rs. %,.2f".format(product.price),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                StatusPill("In Stock")
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {},
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f).height(38.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) { Text("Add") }

                    Button(
                        onClick = { onView(product) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f).height(38.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53955),
                            contentColor = Color.White
                        )
                    ) { Text("Buy") }
                }
            }
        }
    }
}

/* ---------------- STOCK PILL ---------------- */
@Composable
private fun StatusPill(text: String) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFDFF4E5),
        contentColor = Color(0xFF1E8E3E)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

/* ---------------- MISC ---------------- */
@Composable
private fun SectionTitle(title: String, onSeeAll: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        if (onSeeAll != null) TextButton(onClick = onSeeAll) { Text("See all") }
    }
}

@Composable
private fun QuickActionsRow(onProducts: () -> Unit, onCart: () -> Unit, onAccount: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionCard("Products", { Icon(Icons.Filled.ShoppingBag, null) }, Modifier.weight(1f), onProducts)
        ActionCard("Cart", { Icon(Icons.Filled.ShoppingCart, null) }, Modifier.weight(1f), onCart)
        ActionCard("Account", { Icon(Icons.Filled.Person, null) }, Modifier.weight(1f), onAccount)
    }
}

@Composable
private fun ActionCard(title: String, icon: @Composable () -> Unit, modifier: Modifier, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) { icon() }
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    (start * (1 - fraction) + stop * fraction)

private fun scalingForItem(
    index: Int,
    state: LazyListState,
    viewportWidthPx: Int,
    itemWidthDp: Dp,
    minScale: Float = FEATURED_MIN_SCALE,
    maxScale: Float = FEATURED_MAX_SCALE
): Float {
    if (viewportWidthPx <= 0) return 1f
    val item: LazyListItemInfo = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return 1f
    val itemCenter = item.offset + item.size / 2f
    val viewportCenter = viewportWidthPx / 2f
    val distance = abs(viewportCenter - itemCenter)
    val norm = min(1f, distance / (viewportWidthPx * 0.5f))
    return lerp(maxScale, minScale, norm).coerceIn(0.6f, 1.6f)
}
