package com.example.proyectofinal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import coil.compose.AsyncImage
import com.example.proyectofinal.data.SessionManager
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.utils.CartManager
import com.example.proyectofinal.utils.FirestoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

@Composable
fun ProductDetailScreen(
    product: Product,
    isLoggedIn: Boolean,
    onBackClick: () -> Unit,
    onRequireLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    
    var quantity by remember { mutableStateOf(1) }
    val scrollState = rememberScrollState()
    
    // Lógica para el efecto Zoom en la imagen
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleVal by animateFloatAsState(if (isPressed) 1.3f else 1.0f, label = "zoom_detail")

    // Estados para Wishlist
    var isInWishlist by remember { mutableStateOf(false) }
    
    // Estados para animación de vuelo
    val flyAnimX = remember { Animatable(0f) }
    val flyAnimY = remember { Animatable(0f) }
    val flyScale = remember { Animatable(1f) }
    val flyAlpha = remember { Animatable(0f) }
    var isFlying by remember { mutableStateOf(false) }
    
    // Estados para Reseñas
    var reviews by remember { mutableStateOf<List<FirestoreHelper.ProductReview>>(emptyList()) }
    var newComment by remember { mutableStateOf("") }
    var newRating by remember { mutableStateOf(5f) }
    var isSubmittingReview by remember { mutableStateOf(false) }

    // Cargar datos iniciales
    LaunchedEffect(product.id) {
        if (isLoggedIn) {
            val wishlist = FirestoreHelper.getWishlist(sessionManager.getUserEmail())
            isInWishlist = wishlist.contains(product.id)
        }
        reviews = FirestoreHelper.getReviews(product.id)
    }

    // Manejo del botón de retroceder nativo
    BackHandler {
        onBackClick()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp) 
        ) {
            // --- IMAGEN PRINCIPAL CON ZOOM ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .background(Color(0xFFF8F8F8))
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .scale(scaleVal) // Aplicamos el zoom
                        .clickable(interactionSource = interactionSource, indication = null) { 
                            // Solo para activar el interactionSource
                        },
                    contentScale = ContentScale.Fit
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FloatingCircleButton(icon = Icons.AutoMirrored.Filled.ArrowBack, onClick = onBackClick)
                    Row {
                        FloatingCircleButton(icon = Icons.Default.Share, onClick = {})
                        Spacer(modifier = Modifier.width(8.dp))
                        FloatingCircleButton(
                            icon = Icons.Default.ShoppingCart,
                            onClick = { 
                                // Navegar al carrito si se desea
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FloatingCircleButton(
                            icon = if (isInWishlist) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            iconColor = if (isInWishlist) Color.Red else Color.White,
                            onClick = {
                                if (isLoggedIn) {
                                    scope.launch {
                                        val success = FirestoreHelper.toggleWishlist(sessionManager.getUserEmail(), product.id)
                                        if (success) isInWishlist = !isInWishlist
                                    }
                                } else {
                                    onRequireLogin()
                                }
                            }
                        )
                    }
                }

                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    color = AndesOrange,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "OFERTA LIMITADA ${product.discount}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // --- INFORMACIÓN DE PRECIO Y TÍTULO ---
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(text = product.price, fontSize = 32.sp, fontWeight = FontWeight.Black, color = AndesOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = product.oldPrice,
                                fontSize = 16.sp,
                                color = Color.Gray,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough)
                            )
                        }
                        Surface(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "¡Precio más bajo en 30 días!",
                                color = AndesOrange,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Termina en:", fontSize = 10.sp, color = Color.Gray)
                        CountdownTimerDetail()
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                    Text(text = " ${product.rating} ", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "(${product.reviews} reseñas) · +5k vendidos", fontSize = 13.sp, color = Color.Gray)
                }
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF4F4F4))

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DetailBenefitItem(Icons.Default.Check, "Envío gratis")
                DetailBenefitItem(Icons.Default.Refresh, "90 días dev.")
                DetailBenefitItem(Icons.Default.Lock, "Seguro")
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF4F4F4))

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Cantidad", fontWeight = FontWeight.Bold)
                    Text("Stock disponible: ${product.stock}", fontSize = 12.sp, color = if (product.stock <= 5) Color.Red else Color.Gray)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.background(Color(0xFFEEEEEE), CircleShape), tint = Color.Black)
                    }
                    Text(
                        text = quantity.toString(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    IconButton(onClick = { if (quantity < product.stock) quantity++ }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.background(Color(0xFFEEEEEE), CircleShape), tint = Color.Black)
                    }
                }
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF4F4F4))

            // --- SECCIÓN DE RESEÑAS ---
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reseñas de clientes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                if (reviews.isEmpty()) {
                    Text("Aún no hay reseñas. ¡Sé el primero en calificar!", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                    reviews.take(5).forEach { review ->
                        ReviewItem(user = review.userName, comment = review.comment, rating = review.rating.toInt())
                    }
                }

                if (isLoggedIn) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    Text("Deja tu opinión", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        repeat(5) { index ->
                            IconButton(onClick = { newRating = (index + 1).toFloat() }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (index < newRating) Color(0xFFFFC107) else Color.LightGray
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newComment,
                        onValueChange = { newComment = it },
                        placeholder = { Text("Escribe aquí tu comentario...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Button(
                        onClick = {
                            if (newComment.isNotBlank()) {
                                isSubmittingReview = true
                                scope.launch {
                                    val success = FirestoreHelper.addReview(
                                        product.id,
                                        FirestoreHelper.ProductReview(
                                            userName = sessionManager.getUserName(),
                                            rating = newRating,
                                            comment = newComment
                                        )
                                    )
                                    if (success) {
                                        newComment = ""
                                        reviews = FirestoreHelper.getReviews(product.id)
                                        Toast.makeText(context, "¡Reseña enviada!", Toast.LENGTH_SHORT).show()
                                    }
                                    isSubmittingReview = false
                                }
                            }
                        },
                        enabled = !isSubmittingReview && newComment.isNotBlank(),
                        modifier = Modifier.padding(top = 8.dp).align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(containerColor = AndesOrange)
                    ) {
                        if (isSubmittingReview) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Text("Enviar")
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF4F4F4))

            Column(modifier = Modifier.padding(16.dp)) {
                Text("Detalles del producto", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (product.description.isBlank()) "Este es un producto de alta calidad de la tienda AndesShop. Cuenta con garantía oficial y envío ultra rápido. Materiales premium y diseño ergonómico para una mejor experiencia de usuario." else product.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }
        }

        // --- BOTONES DE ACCIÓN ---
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            shadowElevation = 20.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier.padding(16.dp).height(50.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 16.dp)) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color.Gray)
                    Text("Tienda", fontSize = 10.sp, color = Color.Gray)
                }
                Button(
                    onClick = { 
                        if (isLoggedIn) { 
                            CartManager.addToCart(product, quantity)
                            scope.launch {
                                isFlying = true
                                flyAlpha.snapTo(1f)
                                flyScale.snapTo(1f)
                                flyAnimX.snapTo(0f)
                                flyAnimY.snapTo(0f)
                                
                                launch {
                                    flyAnimX.animateTo(
                                        targetValue = -300f,
                                        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
                                    )
                                }
                                launch {
                                    flyAnimY.animateTo(
                                        targetValue = 600f,
                                        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
                                    )
                                }
                                launch {
                                    flyScale.animateTo(
                                        targetValue = 0.1f,
                                        animationSpec = tween(durationMillis = 800)
                                    )
                                }
                                launch {
                                    flyAlpha.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 800)
                                    )
                                }
                                delay(800)
                                isFlying = false
                                Toast.makeText(context, "¡Añadido al carrito!", Toast.LENGTH_SHORT).show()
                            }
                        } else { 
                            onRequireLogin() 
                        } 
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(topStart = 25.dp, bottomStart = 25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222))
                ) {
                    Text("Añadir al carrito", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { 
                        if (isLoggedIn) { 
                            CartManager.addToCart(product, quantity)
                            // Aquí podrías navegar directamente al carrito si lo prefieres
                        } else { 
                            onRequireLogin() 
                        } 
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(topEnd = 25.dp, bottomEnd = 25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndesOrange)
                ) {
                    Text("Comprar ahora", fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- ANIMACIÓN DE VUELO ---
        if (isFlying) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .offset { IntOffset(flyAnimX.value.roundToInt(), flyAnimY.value.roundToInt()) }
                    .scale(flyScale.value)
                    .alpha(flyAlpha.value)
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun FloatingCircleButton(icon: ImageVector, iconColor: Color = Color.White, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(36.dp).clickable { onClick() },
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.3f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun DetailBenefitItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF2E7D32))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CountdownTimerDetail() {
    var timeLeft by remember { mutableIntStateOf(3600 * 3 + 15 * 60 + 44) }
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
        TimerBoxDetail(String.format(java.util.Locale.US, "%02d", hours))
        Text(":", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AndesOrange)
        TimerBoxDetail(String.format(java.util.Locale.US, "%02d", minutes))
        Text(":", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AndesOrange)
        TimerBoxDetail(String.format(java.util.Locale.US, "%02d", seconds))
    }
}

@Composable
fun TimerBoxDetail(text: String) {
    Surface(color = AndesOrange, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(horizontal = 2.dp)) {
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
    }
}

@Composable
fun ReviewItem(user: String, comment: String, rating: Int) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(24.dp), shape = CircleShape, color = Color.LightGray) {
                 Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(user, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Row(modifier = Modifier.padding(vertical = 4.dp)) {
            repeat(5) { index ->
                Icon(Icons.Default.Star, contentDescription = null, tint = if (index < rating) Color(0xFFFFC107) else Color.LightGray, modifier = Modifier.size(12.dp))
            }
        }
        Text(comment, fontSize = 13.sp, color = Color.DarkGray)
    }
}
