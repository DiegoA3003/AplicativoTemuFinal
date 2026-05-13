package com.example.proyectofinal.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.proyectofinal.AppScreen
import com.example.proyectofinal.R
import com.example.proyectofinal.data.SessionManager
import com.example.proyectofinal.utils.CartManager
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.ui.theme.AndesPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    BackHandler(onBack = onBackClick)

    val cartItemsWithQty by CartManager.cartItems.collectAsState()
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val discount = sessionManager.getDiscount()
    
    val subtotal = CartManager.getTotal()
    val discountAmount = subtotal * (discount / 100f)
    val totalAmount = subtotal - discountAmount

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Carrito (${cartItemsWithQty.size})", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(10.dp), tint = Color(0xFF2E7D32))
                            Text(" Pago 100% Seguro", fontSize = 10.sp, color = Color(0xFF2E7D32))
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White),
                actions = {
                    TextButton(onClick = { }) {
                        Text("Editar", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            Column {
                if (cartItemsWithQty.isNotEmpty()) {
                    CartSummaryBar(
                        total = "S/ ${String.format(java.util.Locale.US, "%.2f", totalAmount)}",
                        discount = discount,
                        discountAmount = "S/ ${String.format(java.util.Locale.US, "%.2f", discountAmount)}",
                        onCheckoutClick = onCheckoutClick
                    )
                }
                BottomNavigationBar(onNavigate = onNavigate, currentScreen = AppScreen.Cart)
            }
        }
    ) { padding ->
        if (cartItemsWithQty.isEmpty()) {
            EmptyCartView(onBackClick)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF7F7F7))
            ) {
                // 1. Shipping Progress
                item { ShippingProgressHeader() }

                // 2. Items List
                items(cartItemsWithQty) { (product, quantity) ->
                    CartItemCardPremium(
                        product = product,
                        quantity = quantity,
                        onDelete = { CartManager.removeFromCart(product.id) },
                        onQuantityChange = { newQty -> CartManager.updateQuantity(product.id, newQty) }
                    )
                }

                // 3. Coupons / Payment Methods Info
                item { AdditionalCartInfo() }
                
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun ShippingProgressHeader() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("¡Has calificado para ENVÍO GRATIS!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = Color(0xFF2E7D32),
                trackColor = Color(0xFFE8F5E9),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun CartItemCardPremium(
    product: Product, 
    quantity: Int, 
    onDelete: () -> Unit,
    onQuantityChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                // Product Image
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF8F8F8)
                ) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp),
                        contentScale = ContentScale.Fit,
                        placeholder = painterResource(R.drawable.logo_andes)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Product Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name, 
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.Medium, 
                        maxLines = 2, 
                        color = Color.Black,
                        lineHeight = 18.sp
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text("Variante: Predeterminado", fontSize = 11.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(text = product.price, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = product.oldPrice, 
                            fontSize = 12.sp, 
                            color = Color.Gray, 
                            style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Quantity and Delete
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(20.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) onQuantityChange(quantity - 1) }, 
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, null, tint = if(quantity > 1) Color.Black else Color.LightGray)
                            }
                            Text(
                                text = quantity.toString(), 
                                modifier = Modifier.padding(horizontal = 10.dp),
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = { onQuantityChange(quantity + 1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.Black)
                            }
                        }
                        
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color(0xFFEEEEEE))
            
            // Delivery Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                Text(
                    text = " Llegada estimada: 5-10 de Octubre", 
                    fontSize = 11.sp, 
                    color = Color(0xFF2E7D32), 
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.weight(1f))
                Text("Envío GRATIS", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdditionalCartInfo() {
    Column(modifier = Modifier.padding(16.dp)) {
        // Coupon Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.5.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, null, tint = AndesOrange, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Cupones de descuento", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Ver ofertas >", color = AndesOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SecurityBadge(Icons.Default.Lock, "Pago Seguro")
            SecurityBadge(Icons.Default.Refresh, "Devolución 90 días")
            SecurityBadge(Icons.Default.CheckCircle, "Garantía Andes")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Payment Icons Placeholder
        Text(
            "MÉTODOS DE PAGO ACEPTADOS", 
            fontSize = 10.sp, 
            color = Color.Gray, 
            modifier = Modifier.fillMaxWidth(), 
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            PaymentIconPlaceholder("VISA")
            PaymentIconPlaceholder("MC")
            PaymentIconPlaceholder("AMEX")
            PaymentIconPlaceholder("PAYPAL")
        }
    }
}

@Composable
fun SecurityBadge(icon: ImageVector, text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
        Text(text, fontSize = 9.sp, color = Color.Gray)
    }
}

@Composable
fun PaymentIconPlaceholder(name: String) {
    Surface(
        modifier = Modifier.padding(horizontal = 4.dp).size(width = 40.dp, height = 24.dp),
        shape = RoundedCornerShape(4.dp),
        color = Color(0xFFF0F0F0),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(name, fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color.DarkGray)
        }
    }
}

@Composable
fun CartSummaryBar(total: String, discount: Int = 0, discountAmount: String = "", onCheckoutClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 15.dp,
        color = Color.White
    ) {
        Column {
            // Price breakdown mini
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subtotal", fontSize = 12.sp, color = Color.Gray)
                Text("S/ ${String.format(java.util.Locale.US, "%.2f", CartManager.getTotal())}", fontSize = 12.sp, color = Color.Gray)
            }
            if (discount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Cupón ganado ($discount%)", fontSize = 12.sp, color = Color.Red)
                    Text("-$discountAmount", fontSize = 12.sp, color = Color.Red)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Envío", fontSize = 12.sp, color = Color.Gray)
                Text("GRATIS", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color(0xFFEEEEEE))

            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total (inc. IGV):", fontSize = 11.sp, color = Color.Gray)
                    Text(total, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.Black)
                }
                Button(
                    onClick = onCheckoutClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
                    modifier = Modifier.height(50.dp).width(180.dp),
                    shape = RoundedCornerShape(25.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Pagar Ahora", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyCartView(onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = Color(0xFFF5F5F5)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.LightGray)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Tu carrito está vacío", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
        Text("¡Agrega productos y aprovecha el envío gratis!", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onContinueShopping,
            colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
            modifier = Modifier.height(48.dp).padding(horizontal = 40.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Ir a comprar", fontWeight = FontWeight.Bold)
        }
    }
}
