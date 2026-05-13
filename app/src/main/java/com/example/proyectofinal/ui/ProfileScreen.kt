package com.example.proyectofinal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.AppScreen
import com.example.proyectofinal.data.SessionManager
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.ui.theme.AndesPurple

import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.automirrored.filled.ExitToApp

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit, 
    onLogout: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onProductClick: (Product) -> Unit = {}
) {
    BackHandler(onBack = onBackClick)
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    val userName = sessionManager.getUserName()
    val userEmail = sessionManager.getUserEmail()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Todos", "Procesando", "Enviado", "Entregado", "Devoluciones")

    Scaffold(
        bottomBar = {
            BottomNavigationBar(onNavigate = onNavigate, currentScreen = AppScreen.Profile)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF7F7F7))
                .verticalScroll(rememberScrollState())
        ) {
            // --- CABECERA DINÁMICA ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(AndesOrange, AndesPurple)))
                    .padding(top = 32.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(70.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.3f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(userName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text(userEmail, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        Text("Modo: ${sessionManager.getLoginMethod().uppercase()}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { /* Config */ }) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White)
                    }
                }
            }

            // --- MIS PEDIDOS ---
            SectionTitle("Mis Pedidos")
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.White,
                        contentColor = AndesOrange,
                        edgePadding = 16.dp,
                        divider = {},
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = AndesOrange
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = { Text(title, fontSize = 12.sp, fontWeight = if(selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal) }
                            )
                        }
                    }
                    
                    var userOrders by remember { mutableStateOf<List<com.example.proyectofinal.utils.Order>>(emptyList()) }
                    var isLoadingOrders by remember { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        userOrders = com.example.proyectofinal.utils.FirestoreHelper.getOrders().filter { it.userEmail == sessionManager.getUserEmail() }
                        isLoadingOrders = false
                    }

                    val filteredOrders = if (selectedTabIndex == 0) userOrders else userOrders.filter { it.status == tabs[selectedTabIndex] }
                    
                    if (isLoadingOrders) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AndesOrange, modifier = Modifier.size(24.dp))
                        }
                    } else if (filteredOrders.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No tienes pedidos ${tabs[selectedTabIndex].lowercase()}", color = Color.Gray, fontSize = 13.sp)
                        }
                    } else {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredOrders.forEach { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Pedido: ${order.id.takeLast(6).uppercase()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            StatusBadgeProfile(order.status)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${order.items.size} productos • S/ ${String.format(java.util.Locale.US, "%.2f", order.total)}", fontSize = 13.sp, color = Color.DarkGray)
                                        Text(java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(order.timestamp)), fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- MI LISTA DE DESEOS (WISHLIST) ---
            SectionTitle("Mi Lista de Deseos")
            var wishlistProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
            var isLoadingWishlist by remember { mutableStateOf(true) }

            LaunchedEffect(userEmail) {
                val wishlistIds = com.example.proyectofinal.utils.FirestoreHelper.getWishlist(userEmail)
                if (wishlistIds.isNotEmpty()) {
                    val allProducts = com.example.proyectofinal.utils.FirestoreHelper.getProducts()
                    wishlistProducts = allProducts.filter { wishlistIds.contains(it.id) }
                }
                isLoadingWishlist = false
            }

            if (isLoadingWishlist) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AndesOrange, modifier = Modifier.size(24.dp))
                }
            } else if (wishlistProducts.isEmpty()) {
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tu lista está vacía", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(wishlistProducts.size) { index ->
                        val product = wishlistProducts[index]
                        WishlistItem(product = product, onClick = { 
                            onProductClick(product)
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // BOTÓN CERRAR SESIÓN FUNCIONAL
            Button(
                onClick = {
                    sessionManager.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar Sesión", color = Color.Red, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        fontSize = 16.sp,
        fontWeight = FontWeight.Black,
        color = Color.Black
    )
}

@Composable
fun StatusBadgeProfile(status: String) {
    val color = when (status) {
        "Pendiente" -> Color(0xFFFFB300)
        "Enviado" -> Color(0xFF2196F3)
        "Entregado" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun WishlistItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFFF9F9F9)),
                contentAlignment = Alignment.Center
            ) {
                coil.compose.AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = product.price,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AndesOrange
                )
            }
        }
    }
}
