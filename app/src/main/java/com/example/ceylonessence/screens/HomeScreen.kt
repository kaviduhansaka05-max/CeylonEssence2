package com.example.ceylonessence.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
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

/* ---------------- Sizes for Hot Sellers Carousel ---------------- */
private val FEATURED_CARD_WIDTH = 236.dp
private val FEATURED_CARD_HEIGHT = 260.dp   // 🔼 taller hot-seller cards
private const val FEATURED_MAX_SCALE = 1.32f
private const val FEATURED_MIN_SCALE = 0.94f

/* ---------------- MAIN HOME SCREEN ---------------- */
@Composable
fun HomeScreen(
    navController: NavHostController,
    state: AuthState
) {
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

    // Scrollable page
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting
        Column {
            Text("Discover", style = MaterialTheme.typography.titleMedium)
            Text(
                "Welcome, $name",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 🎥 Video Banner Carousel (muted autoplay)
        HomeVideoBanner()

        // Dynamic categories (from data)
        // Dynamic categories (use both API + Offline fallback)
        val allItems = remember {
            // Load from featured + offline data to ensure categories exist
            (hot?.featured ?: emptyList()) + OfflineProducts.load(ctx)
        }
        val dynamicCategories = remember(allItems) {
            buildList {
                add("All")
                addAll(
                    allItems.mapNotNull { product ->
                        // Some of your products may not have category property defined, fallback by name detection
                        product.category?.trim()
                            ?: when {
                                product.name.contains("Perfume", true) -> "Perfume"
                                product.name.contains("Cream", true) -> "Skincare"
                                product.name.contains("Tea", true) -> "Tea"
                                product.name.contains("Oil", true) -> "Herbal"
                                else -> ""
                            }
                    }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .sorted()
                )
            }
        }


        // Categories section
        SectionTitle("Category", onSeeAll = { navController.navigate(AppScreen.product.name) })
        ScalingCategoryRow(
            categories = dynamicCategories,
            onClick = { navController.navigate(AppScreen.product.name) }
        )

        // Offline chip if needed
        if (hot?.error != null && featured.isEmpty()) {
            AssistChip(onClick = {}, label = { Text("Showing offline products: ${hot.error}") })
        }

        // Hot Sellers
        SectionTitle("Hot sellers")
        if (featured.isNotEmpty()) {
            FeaturedCarousel(
                items = featured,
                onView = { p ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("productId", p.id)
                    navController.navigate(AppScreen.productdescription.name)
                }
            )
        } else {
            HeroDiscoverCard(
                title = "Skincare Serum",
                subtitle = "Glow & hydrate",
                chip = "Trending",
                cta = "Shop now",
                onCta = { navController.navigate(AppScreen.product.name) }
            )
        }

        // Quick actions row
        SectionTitle("Quick actions")
        QuickActionsRow(
            onProducts = { navController.navigate(AppScreen.product.name) },
            onCart = { navController.navigate(AppScreen.cart.name) },
            onAccount = { navController.navigate(AppScreen.account.name) }
        )
    }
}

/* ---------------- 🎥 VIDEO HERO BANNER ---------------- */
@Composable
private fun HomeVideoBanner() {
    val context = LocalContext.current
    val videos = remember { DataSource.carouselItems }

    // ExoPlayer setup (muted autoplay)
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            videos.forEach { video ->
                val mediaItem = MediaItem.fromUri(Uri.parse(video.videoUrl))
                addMediaItem(mediaItem)
            }
            prepare()
            playWhenReady = true
            volume = 0f // 🔇 muted
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp) // cinematic height
            .clip(RoundedCornerShape(24.dp))
    ) {
        // Video player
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

        // Gradient overlay (cinematic fade)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                    )
                )
        )

        // Text overlay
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
            ) {
                Text("Shop Now")
            }
        }
    }
}

/* ---------------- HERO CARD (Fallback) ---------------- */
@Composable
private fun HeroDiscoverCard(
    title: String,
    subtitle: String,
    chip: String,
    cta: String,
    onCta: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
        )
    )
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().height(170.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(gradient).padding(16.dp)
        ) {
            AssistChip(onClick = {}, label = { Text(chip) }, modifier = Modifier.align(Alignment.TopStart))
            Column(Modifier.align(Alignment.BottomStart)) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = onCta, shape = RoundedCornerShape(24.dp)) { Text(cta) }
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
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                FeaturedCard(product, scale) { onView(product) }
            }
        }
    }
}

/* ---------------- CATEGORY ROW ---------------- */
@Composable
private fun ScalingCategoryRow(categories: List<String>, onClick: (String) -> Unit) {
    val state = rememberLazyListState()
    var listSize by remember { mutableStateOf(IntSize.Zero) }
    val scope = rememberCoroutineScope()

    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { listSize = it.size }
    ) {
        itemsIndexed(categories) { index, label ->
            val scale = remember(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset, listSize) {
                derivedStateOf {
                    scalingForItem(
                        index = index,
                        state = state,
                        viewportWidthPx = if (listSize.width > 0) listSize.width else return@derivedStateOf 1f,
                        itemWidthDp = 90.dp,
                        minScale = 0.92f,
                        maxScale = 1.18f
                    )
                }
            }.value

            FilterChip(
                selected = index == 0,
                onClick = {
                    onClick(label)
                    if (listSize.width > 0) {
                        scope.launch { state.animateCenterItem(index, listSize.width, 90.dp) }
                    }
                },
                label = { Text(label) },
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .height(42.dp)
                    .width(100.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            )
        }
    }
}

private suspend fun LazyListState.animateCenterItem(index: Int, viewportWidthPx: Int, itemWidth: Dp) {
    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val itemCenter = item.offset + item.size / 2f
    val viewportCenter = viewportWidthPx / 2f
    animateScrollBy(itemCenter - viewportCenter)
}

/* ---------------- CARDS, ACTIONS, HELPERS ---------------- */
@Composable
private fun FeaturedCard(product: Product, scale: Float, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .width(FEATURED_CARD_WIDTH)
            .height(FEATURED_CARD_HEIGHT)
            .graphicsLayer(scaleX = scale, scaleY = scale),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (scale > 1f) 8.dp else 2.dp)
    ) {
        Column {
            ProductImage(
                raw = product.image_url,
                modifier = Modifier.fillMaxWidth().height(160.dp), // 🔼 image area taller
                contentScale = ContentScale.Crop
            )
            Column(Modifier.padding(14.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text("Rs. %,.2f".format(product.price),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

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
private fun ActionCard(title: String, icon: @Composable () -> Unit, modifier: Modifier = Modifier, onClick: () -> Unit) {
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

/* ---------------- HELPERS ---------------- */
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
