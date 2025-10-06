package com.example.ceylonessence.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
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

/* ========= Hot-sellers card sizing & scale =========
 * Slightly THINNER, a bit TALLER, and a smidge more center zoom.
 */
private val FEATURED_CARD_WIDTH = 236.dp
private val FEATURED_CARD_HEIGHT = 220.dp
private const val FEATURED_MAX_SCALE = 1.32f
private const val FEATURED_MIN_SCALE = 0.94f

@Composable
fun HomeScreen(
    navController: NavHostController,
    state: AuthState
) {
    val name = state.user?.name?.takeIf { it.isNotBlank() } ?: "there"

    val api = LocalApi.current
    val ctx = LocalContext.current
    val offline = remember { OfflineProducts.load(ctx).take(8) }


    val vm: HomeViewModel? = api?.let { viewModel(factory = HomeVMFactory(ProductRepository(it, ctx))) }

    val hot = vm?.state?.collectAsState()?.value
    LaunchedEffect(vm != null) { if (vm != null) vm.loadFeatured() }

    val featured: List<Product> = when {
        hot == null || hot.isLoading -> emptyList()
        hot.featured.isNotEmpty()     -> hot.featured
        else                          -> offline
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // greeting
        Column {
            Text("Discover", style = MaterialTheme.typography.titleMedium)
            Text(
                "Welcome, $name",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1) Search
        SearchBarRow(onClick = { navController.navigate(AppScreen.product.name) })

        // 2) Banner (taller)
        BannerHero(
            title = "Preserve Youthful Radiance",
            subtitle = "Therapeutic papaya & saffron blend with ancient botanicals.",
            cta = "Shop now",
            onCta = { navController.navigate(AppScreen.product.name) }
        )

        // 3) Categories ABOVE hot sellers
        SectionTitle("Category", onSeeAll = { navController.navigate(AppScreen.product.name) })
        ScalingCategoryRow(
            categories = listOf("All", "Perfume", "Skincare", "Face Wash", "Tea", "Herbal"),
            onClick = { navController.navigate(AppScreen.product.name) }
        )

        // offline chip if needed
        if (hot?.error != null && featured.isEmpty()) {
            AssistChip(onClick = {}, label = { Text("Showing offline products: ${hot.error}") })
        }

        // 4) Hot sellers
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
            // graceful fallback if list is empty while loading
            HeroDiscoverCard(
                title = "Skincare Serum",
                subtitle = "Glow & hydrate",
                chip = "Trending",
                cta = "Shop now",
                onCta = { navController.navigate(AppScreen.product.name) }
            )
        }

        SectionTitle("Quick actions")
        QuickActionsRow(
            onProducts = { navController.navigate(AppScreen.product.name) },
            onCart = { navController.navigate(AppScreen.cart.name) },
            onAccount = { navController.navigate(AppScreen.account.name) }
        )
    }
}

/* ---------------------- banner ---------------------- */

@Composable
private fun BannerHero(
    title: String,
    subtitle: String,
    cta: String,
    onCta: () -> Unit
) {
    val gradient = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
        )
    )
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp) // ← taller banner
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(16.dp)
        ) {
            Column(Modifier.align(Alignment.CenterStart)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onCta,
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) { Text(cta) }
            }
        }
    }
}

/* ---------------------- hero (fallback) ---------------------- */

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
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onCta,
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) { Text(cta) }
            }
        }
    }
}

/* ---------------------- search ---------------------- */

@Composable
private fun SearchBarRow(onClick: () -> Unit) {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        readOnly = true,
        placeholder = { Text("Search products…") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            FilledIconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Go")
            }
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp)
    )
}

/* ---------------------- HOT SELLERS carousel ---------------------- */

@Composable
private fun FeaturedCarousel(
    items: List<Product>,
    onView: (Product) -> Unit
) {
    val state = rememberLazyListState()
    var listSize by remember { mutableStateOf(IntSize.Zero) }

    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(8.dp),          // slightly less gap
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height((FEATURED_CARD_HEIGHT * FEATURED_MAX_SCALE) + 10.dp)
            .onGloballyPositioned { listSize = it.size }
    ) {
        itemsIndexed(items) { index, product ->
            val scale = remember(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset, listSize) {
                derivedStateOf {
                    scalingForItem(
                        index = index,
                        state = state,
                        viewportWidthPx = if (listSize.width > 0) listSize.width else return@derivedStateOf 1f,
                        itemWidthDp = FEATURED_CARD_WIDTH,
                        minScale = FEATURED_MIN_SCALE,
                        maxScale = FEATURED_MAX_SCALE
                    )
                }
            }.value

            // reserve room for max size so neighbors never touch
            Box(
                modifier = Modifier
                    .width(FEATURED_CARD_WIDTH * FEATURED_MAX_SCALE)
                    .height(FEATURED_CARD_HEIGHT * FEATURED_MAX_SCALE),
                contentAlignment = Alignment.Center
            ) {
                FeaturedCard(product = product, scale = scale, onClick = { onView(product) })
            }
        }
    }
}

@Composable
private fun FeaturedCard(product: Product, scale: Float, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .width(FEATURED_CARD_WIDTH)      // thinner
            .height(FEATURED_CARD_HEIGHT)     // taller
            .graphicsLayer(
                scaleX = scale.coerceIn(0.6f, 1.6f),  // stronger center zoom
                scaleY = scale.coerceIn(0.6f, 1.6f)
            ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (scale > 1f) 8.dp else 2.dp)
    ) {
        Column {
            ProductImage(
                raw = product.image_url,
                modifier = Modifier.fillMaxWidth().height(140.dp), // give the image a bit more height
                contentScale = ContentScale.Crop
            )
            Column(Modifier.padding(14.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Rs. %,.2f".format(product.price),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

/* ---------------------- categories & actions ---------------------- */

@Composable
private fun ScalingCategoryRow(categories: List<String>, onClick: (String) -> Unit) {
    val state = rememberLazyListState()
    var listSize by remember { mutableStateOf(IntSize.Zero) }
    val scope = rememberCoroutineScope()

    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth().onGloballyPositioned { listSize = it.size }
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
                    .height(40.dp)
                    .width(90.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            )
        }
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
@Composable
private fun SectionTitle(title: String, onSeeAll: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        if (onSeeAll != null) TextButton(onClick = onSeeAll) { Text("See all") }
    }
}

/* ---------------------- helpers ---------------------- */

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
private suspend fun LazyListState.animateCenterItem(index: Int, viewportWidthPx: Int, itemWidth: Dp) {
    val item: LazyListItemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val itemCenter = item.offset + item.size / 2f
    val viewportCenter = viewportWidthPx / 2f
    animateScrollBy(itemCenter - viewportCenter)
}
