package com.example.proyectofinal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import coil.compose.AsyncImage
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.AppScreen
import com.example.proyectofinal.R
import com.example.proyectofinal.data.SessionManager
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.ui.theme.AndesPurple
import com.example.proyectofinal.utils.FirestoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Category(val id: Int, val name: String, val icon: ImageVector)

data class Product(
    val id: String,
    val name: String,
    val price: String,
    val oldPrice: String,
    val discount: String,
    val imageUrl: String,
    val categoryId: Int,
    val description: String = "Sin descripción disponible.",
    val stock: Int = 10,
    val soldPercentage: Float = 0.7f,
    val rating: Float = 4.8f,
    val reviews: String = "1.2k"
)

val mockCategories = listOf(
    Category(0, "Todos", Icons.Default.Menu),
    Category(1, "Ropa", Icons.Default.Person),
    Category(2, "Accesorios", Icons.Default.ThumbUp),
    Category(3, "Hogar", Icons.Default.Home),
    Category(4, "Tech", Icons.Default.Phone),
    Category(5, "Belleza", Icons.Default.Face),
    Category(6, "Calzado", Icons.Default.Star)
)

val mockProducts = listOf(
    Product("1", "Audífonos Inalámbricos Pro", "S/ 45.90", "S/ 115.00", "-60%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/devices/wireless-headphones.jpg", 4, "Audífonos con cancelación de ruido y batería de larga duración.", 50, 0.85f),
    Product("2", "Reloj Inteligente Sport", "S/ 89.00", "S/ 162.00", "-45%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/devices/smartwatch.jpg", 4, "Monitoriza tu salud y actividad física con estilo.", 30, 0.65f),
    Product("3", "Mochila Impermeable", "S/ 35.00", "S/ 116.00", "-70%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/fashion/backpack.jpg", 2, "Espaciosa y resistente al agua, ideal para viajes.", 100, 0.92f),
    Product("4", "Cámara de Seguridad WiFi", "S/ 120.00", "S/ 171.00", "-30%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/devices/security-camera.jpg", 4, "Vigila tu hogar desde cualquier lugar con resolución HD.", 20, 0.40f),
    Product("5", "Teclado Mecánico RGB", "S/ 85.00", "S/ 300.00", "-50%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/devices/keyboard.jpg", 4, "Teclas retroiluminadas y respuesta táctil para gaming.", 15, 0.77f),
    Product("6", "Lámpara de Escritorio LED", "S/ 25.50", "S/ 127.00", "-80%", "https://res.cloudinary.com/demo/image/upload/v1652345767/docs/home/desk-lamp.jpg", 3, "Iluminación ajustable para proteger tu vista.", 40, 0.95f)
)

@Composable
fun ProductShowcaseScreen(
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableIntStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isWelcomeOfferActive by remember { mutableStateOf(false) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var promoConfig by remember { mutableStateOf(mapOf("title" to "¡OFERTA DE BIENVENIDA!", "subtitle" to "Hasta 90% de descuento")) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    var wishlist by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            wishlist = FirestoreHelper.getWishlist(sessionManager.getUserEmail())
        }
    }

    val welcomeProducts = remember(isWelcomeOfferActive, products) {
        if (isWelcomeOfferActive) {
            products.shuffled().take(5).map { p ->
                val numericPrice = p.price.replace("S/ ", "").replace(",", "").toDoubleOrNull() ?: 50.0
                val newPrice = numericPrice * 0.1
                p.copy(
                    price = "S/ ${String.format("%.2f", newPrice)}",
                    oldPrice = p.price,
                    discount = "-90%"
                )
            }
        } else emptyList()
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing || products.isEmpty()) {
            val fetchedProducts = FirestoreHelper.getProducts()
            if (fetchedProducts.isNotEmpty()) {
                products = fetchedProducts
            }
            promoConfig = FirestoreHelper.getPromoConfig()
            delay(500) // Un pequeño delay para suavidad visual si carga muy rápido
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        isRefreshing = true
    }

    BackHandler(enabled = selectedCategoryId != 0 || searchQuery.isNotEmpty() || isWelcomeOfferActive) {
        if (isWelcomeOfferActive) {
            isWelcomeOfferActive = false
        } else {
            selectedCategoryId = 0
            searchQuery = ""
        }
    }

    val filteredProducts = if (isWelcomeOfferActive) {
        welcomeProducts
    } else {
        products.filter { product ->
            val matchesCategory = selectedCategoryId == 0 || product.categoryId == selectedCategoryId
            val matchesSearch = searchQuery.isEmpty() || 
                                product.name.contains(searchQuery, ignoreCase = true) ||
                                product.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF4F4F9))
    ) {
        HeaderSection(searchQuery, onQueryChange = { searchQuery = it })

        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = AndesOrange,
                trackColor = Color.Transparent
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f)
        ) {
            item(span = { GridItemSpan(2) }) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(mockCategories) { category ->
                            CategoryItem(
                                category = category,
                                isSelected = selectedCategoryId == category.id,
                                onClick = { 
                                    selectedCategoryId = category.id 
                                    searchQuery = "" 
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (searchQuery.isEmpty() && selectedCategoryId == 0 && !isWelcomeOfferActive) {
                item(span = { GridItemSpan(2) }) { TrustBadges() }
                item(span = { GridItemSpan(2) }) { 
                    PromotionalBanner(
                        isLoggedIn = isLoggedIn,
                        config = promoConfig,
                        onObtainClick = {
                            if (!isLoggedIn) {
                                onLoginClick()
                            } else {
                                isWelcomeOfferActive = true
                            }
                        }
                    ) 
                }
                item(span = { GridItemSpan(2) }) { FlashSaleSection(products, onProductClick) }
            }

            item(span = { GridItemSpan(2) }) {
                val listTitle = if (isWelcomeOfferActive) "🔥 TUS OFERTAS DE BIENVENIDA (-90%)"
                                else if (searchQuery.isNotEmpty()) "Resultados para \"$searchQuery\"" 
                                else if (selectedCategoryId != 0) "Categoría: ${mockCategories.find { it.id == selectedCategoryId }?.name}"
                                else "Recomendado para ti"
                
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = listTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isWelcomeOfferActive) AndesOrange else Color.Black
                    )
                    if (isWelcomeOfferActive) {
                        Text(
                            "Ver todo >", 
                            fontSize = 12.sp, 
                            color = Color.Gray, 
                            modifier = Modifier.clickable { isWelcomeOfferActive = false }
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Text("No hay resultados", color = Color.Gray)
                        }
                    }
                }
            } else {
                items(filteredProducts) { product ->
                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                        ProductCard(
                            product = product,
                            isInWishlist = wishlist.contains(product.id),
                            onWishlistClick = {
                                if (isLoggedIn) {
                                    scope.launch {
                                        val success = FirestoreHelper.toggleWishlist(sessionManager.getUserEmail(), product.id)
                                        if (success) {
                                            wishlist = if (wishlist.contains(product.id)) {
                                                wishlist - product.id
                                            } else {
                                                wishlist + product.id
                                            }
                                        }
                                    }
                                } else {
                                    onLoginClick()
                                }
                            },
                            onClick = { onProductClick(product) }
                        )
                    }
                }
            }
            
            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        if (!isLoggedIn) {
            RegistrationFixedButton(onClick = onLoginClick)
        } else {
            BottomNavigationBar(onNavigate = onNavigate)
        }
    }
}

@Composable
fun BottomNavigationBar(onNavigate: (AppScreen) -> Unit, currentScreen: AppScreen = AppScreen.Showcase) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 15.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.Home, "Inicio", currentScreen == AppScreen.Showcase) { onNavigate(AppScreen.Showcase) }
            BottomNavItem(Icons.Default.Menu, "Categorías", currentScreen == AppScreen.Categories) { onNavigate(AppScreen.Categories) }
            BottomNavItem(Icons.Default.Person, "Tú", currentScreen == AppScreen.Profile) { onNavigate(AppScreen.Profile) }
            BottomNavItem(Icons.Default.ShoppingCart, "Carrito", currentScreen == AppScreen.Cart) { onNavigate(AppScreen.Cart) }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) AndesOrange else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) AndesOrange else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun HeaderSection(query: String, onQueryChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(colors = listOf(AndesOrange, AndesPurple)))
            .padding(bottom = 12.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OFERTAS ANDES", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                }
            }
            SearchBar(query = query, onQueryChange = onQueryChange)
        }
    }
}

@Composable
fun TrustBadges() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BadgeItem(Icons.Default.CheckCircle, "Envío Gratis")
        BadgeItem(Icons.Default.Refresh, "90 días devol.")
        BadgeItem(Icons.Default.Lock, "Pago Seguro")
    }
}

@Composable
fun BadgeItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF2E7D32))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 9.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PromotionalBanner(isLoggedIn: Boolean, config: Map<String, String>, onObtainClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(100.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFFF9800), Color(0xFFFF5722))))) {
            Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        config["title"] ?: "¡OFERTA DE BIENVENIDA!", 
                        color = Color.White, 
                        fontWeight = FontWeight.Black, 
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        config["subtitle"] ?: "Hasta 90% de descuento", 
                        color = Color.White, 
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onObtainClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        if (isLoggedIn) "VER REGALOS" else "OBTENER", 
                        color = Color.Black, 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun RegistrationFixedButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 15.dp,
        color = Color.White
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AndesPurple)
        ) {
            Text("¡REGÍSTRATE Y GANA PREMIOS!", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

@Composable
fun FlashSaleSection(products: List<Product>, onProductClick: (Product) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).background(Color.White).padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("OFERTAS RELÁMPAGO", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                CountdownTimer()
            }
            Text("Ver todo >", fontSize = 11.sp, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products.take(6)) { product ->
                FlashSaleItem(product, onProductClick)
            }
        }
    }
}

@Composable
fun CountdownTimer() {
    var timeLeft by remember { mutableIntStateOf(3600 * 2 + 45 * 60 + 12) }
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
    }
    val hours = timeLeft / 3600
    val minutes = (timeLeft % 3600) / 60
    val seconds = timeLeft % 60
    Row(verticalAlignment = Alignment.CenterVertically) {
        TimerBox(String.format(java.util.Locale.US, "%02d", hours))
        Text(":", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        TimerBox(String.format(java.util.Locale.US, "%02d", minutes))
        Text(":", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        TimerBox(String.format(java.util.Locale.US, "%02d", seconds))
    }
}

@Composable
fun TimerBox(text: String) {
    Surface(color = Color.Black, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(horizontal = 2.dp)) {
        Text(text = text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
    }
}

@Composable
fun FlashSaleItem(product: Product, onClick: (Product) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 1.2f else 1.0f, label = "scale")

    Column(
        modifier = Modifier
            .width(100.dp)
            .clickable(interactionSource = interactionSource, indication = null) { onClick(product) }
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Surface(modifier = Modifier.size(100.dp), shape = RoundedCornerShape(8.dp), color = Color(0xFFF8F8F8)) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).scale(scale),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.drawable.logo_andes)
                )
            }
            Surface(color = AndesOrange, shape = RoundedCornerShape(bottomEnd = 8.dp), modifier = Modifier.align(Alignment.TopStart)) {
                Text(text = product.discount, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = product.price, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AndesOrange)
        LinearProgressIndicator(
            progress = { product.soldPercentage },
            modifier = Modifier.width(80.dp).height(5.dp),
            color = AndesOrange,
            trackColor = Color(0xFFEEEEEE),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun CategoryItem(category: Category, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(60.dp).clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = if (isSelected) AndesOrange.copy(alpha = 0.2f) else Color.White,
            border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, AndesOrange) else null,
            shadowElevation = 1.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = category.icon, contentDescription = null, tint = if (isSelected) AndesOrange else AndesPurple, modifier = Modifier.size(22.dp))
            }
        }
        Text(text = category.name, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) AndesOrange else Color.DarkGray, maxLines = 1)
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(38.dp),
        shape = RoundedCornerShape(19.dp),
        color = Color.White
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Busca productos, categorías...", color = Color.LightGray, fontSize = 13.sp)
                BasicTextField(
                    value = query, 
                    onValueChange = onQueryChange, 
                    singleLine = true, 
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )
            }
            if (query.isNotEmpty()) Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp).clickable { onQueryChange("") })
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isInWishlist: Boolean = false,
    onWishlistClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 1.15f else 1.0f, label = "scale")

    Card(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth()
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(140.dp).background(Color.White), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(10.dp).scale(scale),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.drawable.logo_andes)
                )

                // Botón de Wishlist
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(30.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onWishlistClick() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.8f),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isInWishlist) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isInWishlist) Color.Red else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(color = AndesOrange, shape = RoundedCornerShape(bottomEnd = 8.dp), modifier = Modifier.align(Alignment.TopStart)) {
                    Text(text = product.discount, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = product.name, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Color.DarkGray, lineHeight = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(10.dp))
                    Text(text = " ${product.rating} | Sold ${product.reviews}", fontSize = 9.sp, color = Color.Gray)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = product.price, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = product.oldPrice, fontSize = 10.sp, color = Color.Gray, style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp)) {
                    Text(text = "Envío gratis", color = Color(0xFF2E7D32), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
        }
    }
}
