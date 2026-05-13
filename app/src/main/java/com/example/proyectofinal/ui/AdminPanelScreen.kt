package com.example.proyectofinal.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.proyectofinal.utils.CloudinaryHelper
import com.example.proyectofinal.utils.FirestoreHelper
import com.example.proyectofinal.ui.mockProducts
import com.example.proyectofinal.ui.mockCategories
import kotlinx.coroutines.launch
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.ui.theme.AndesPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(onLogout: () -> Unit) {
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var orders by remember { mutableStateOf<List<com.example.proyectofinal.utils.Order>>(emptyList()) }
    var users by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var promoConfig by remember { mutableStateOf(mapOf("title" to "", "subtitle" to "")) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Prod, 1: Dash, 2: Pedidos, 3: Banners, 4: Users
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    // Cargar datos al iniciar
    LaunchedEffect(selectedTab) {
        isLoading = true
        when(selectedTab) {
            0 -> products = FirestoreHelper.getProducts()
            1 -> {
                products = FirestoreHelper.getProducts()
                orders = FirestoreHelper.getOrders()
            }
            2 -> orders = FirestoreHelper.getOrders()
            3 -> promoConfig = FirestoreHelper.getPromoConfig()
            4 -> users = FirestoreHelper.getUsers()
        }
        isLoading = false
    }

    Scaffold(
        modifier = Modifier.background(Color(0xFFF0F2F5)),
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(
                            when(selectedTab) {
                                0 -> "Gestión de Productos"
                                1 -> "Panel de Estadísticas"
                                2 -> "Control de Pedidos"
                                3 -> "Configuración Banner"
                                else -> "Lista de Usuarios"
                            }, 
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text("Panel Administrativo", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                actions = {
                    if (selectedTab == 0) {
                        IconButton(onClick = {
                            scope.launch {
                                isLoading = true
                                FirestoreHelper.seedProducts(mockProducts)
                                products = FirestoreHelper.getProducts()
                                isLoading = false
                            }
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Cargar Datos Mock", tint = Color.White)
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AndesPurple,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 12.dp,
                modifier = Modifier.height(70.dp)
            ) {
                val items = listOf(
                    Triple(0, Icons.Default.List, "Productos"),
                    Triple(1, Icons.Default.Info, "Dashboard"),
                    Triple(2, Icons.Default.ShoppingCart, "Pedidos"),
                    Triple(3, Icons.Default.Notifications, "Banners"),
                    Triple(4, Icons.Default.Person, "Usuarios")
                )
                
                items.forEach { (index, icon, label) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AndesOrange,
                            selectedTextColor = AndesOrange,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = AndesOrange.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))) {
            if (isLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = AndesOrange, strokeWidth = 4.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Cargando datos...", color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            } else {
                when (selectedTab) {
                    0 -> ProductManagementView(products, onUpdate = {
                        scope.launch { products = FirestoreHelper.getProducts() }
                    })
                    1 -> DashboardView(products, orders)
                    2 -> OrdersManagementView(orders, onUpdate = {
                        scope.launch { orders = FirestoreHelper.getOrders() }
                    })
                    3 -> BannersManagementView(promoConfig, onUpdate = {
                        scope.launch { promoConfig = FirestoreHelper.getPromoConfig() }
                    })
                    4 -> UsersManagementView(users)
                }
            }
        }
    }
}

@Composable
fun BannersManagementView(config: Map<String, String>, onUpdate: () -> Unit) {
    var title by remember(config) { mutableStateOf(config["title"] ?: "") }
    var subtitle by remember(config) { mutableStateOf(config["subtitle"] ?: "") }
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AndesOrange,
        unfocusedBorderColor = Color.LightGray,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        focusedLabelColor = AndesOrange,
        unfocusedLabelColor = Color.Gray
    )

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Configuración de Banner Principal", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AndesPurple)
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = AndesPurple.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AndesPurple.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Vista Previa en App", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AndesPurple)
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().background(AndesPurple, RoundedCornerShape(12.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(title.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(subtitle, color = Color.White, fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título del Banner") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors,
            singleLine = true
        )

        OutlinedTextField(
            value = subtitle,
            onValueChange = { subtitle = it },
            label = { Text("Subtítulo / Oferta") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors,
            singleLine = true
        )

        Button(
            onClick = {
                scope.launch {
                    isSaving = true
                    val success = FirestoreHelper.updatePromoConfig(title, subtitle)
                    if (success) onUpdate()
                    isSaving = false
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
            shape = RoundedCornerShape(25.dp),
            enabled = !isSaving
        ) {
            if (isSaving) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Actualizar Banner", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun UsersManagementView(users: List<Map<String, String>>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Usuarios Registrados (${users.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(users) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AndesOrange.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    user["name"]?.take(1)?.uppercase() ?: "U",
                                    color = AndesOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(user["name"] ?: "Sin nombre", fontWeight = FontWeight.Bold)
                            Text(user["email"] ?: "Sin email", fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        StatusBadge(user["method"]?.uppercase() ?: "EMAIL")
                    }
                }
            }
        }
    }
}

@Composable
fun ProductManagementView(products: List<Product>, onUpdate: () -> Unit) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isSaving by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                AdminProductItem(
                    product = product,
                    onEdit = { editingProduct = product },
                    onDelete = {
                        scope.launch {
                            FirestoreHelper.deleteProduct(product.id)
                            onUpdate()
                        }
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = AndesOrange,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
        }

        if (showAddDialog || editingProduct != null) {
            ProductDialog(
                product = editingProduct,
                onDismiss = {
                    showAddDialog = false
                    editingProduct = null
                },
                onConfirm = { productMap ->
                    scope.launch {
                        isSaving = true
                        val success = if (editingProduct == null) {
                            FirestoreHelper.addProduct(productMap)
                        } else {
                            FirestoreHelper.updateProduct(editingProduct!!.id, productMap)
                        }
                        
                        if (success) {
                            android.widget.Toast.makeText(context, "Producto guardado con éxito", android.widget.Toast.LENGTH_SHORT).show()
                            onUpdate()
                            showAddDialog = false
                            editingProduct = null
                        } else {
                            android.widget.Toast.makeText(context, "Error al guardar en Firestore", android.widget.Toast.LENGTH_LONG).show()
                        }
                        isSaving = false
                    }
                }
            )
        }
        
        if (isSaving) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AndesOrange)
            }
        }
    }
}

@Composable
fun OrdersManagementView(orders: List<com.example.proyectofinal.utils.Order>, onUpdate: () -> Unit) {
    val scope = rememberCoroutineScope()
    
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay pedidos registrados.", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                OrderCard(order = order, onStatusChange = { newStatus ->
                    scope.launch {
                        FirestoreHelper.updateOrderStatus(order.id, newStatus)
                        onUpdate()
                    }
                })
            }
        }
    }
}

@Composable
fun OrderCard(order: com.example.proyectofinal.utils.Order, onStatusChange: (String) -> Unit) {
    var showDetails by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Pedido #${order.id.takeLast(6).uppercase()}", fontWeight = FontWeight.Black)
                    Text(order.userEmail, fontSize = 12.sp, color = Color.Gray)
                }
                StatusBadge(order.status)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text("Total: S/ ${String.format("%.2f", order.total)}", fontWeight = FontWeight.Bold, color = AndesOrange)
            
            if (showDetails) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                order.items.forEach { item ->
                    Text("• ${item.productName} x${item.quantity} (${item.price})", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (order.status != "Enviado") {
                        Button(
                            onClick = { onStatusChange("Enviado") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = AndesPurple),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Marcar Enviado", fontSize = 11.sp)
                        }
                    }
                    if (order.status != "Entregado") {
                        Button(
                            onClick = { onStatusChange("Entregado") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Marcar Entregado", fontSize = 11.sp)
                        }
                    }
                }
            }
            
            TextButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (showDetails) "Ocultar Detalles" else "Ver Detalles", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when(status) {
        "Pendiente" -> Color(0xFFFF9800)
        "Enviado" -> AndesPurple
        "Entregado" -> Color(0xFF2E7D32)
        else -> Color.Gray
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = status,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun DashboardView(products: List<Product>, orders: List<com.example.proyectofinal.utils.Order>) {
    val lowStockProducts = products.filter { it.stock <= 5 }
    val totalInventoryValue = products.sumOf { 
        (it.price.replace("S/ ", "").replace(",", "").toDoubleOrNull() ?: 0.0) * it.stock
    }
    
    val totalRevenue = orders.filter { it.status == "Entregado" || it.status == "Enviado" }.sumOf { it.total }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Resumen General", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Ventas Totales", "S/ ${String.format("%.2f", totalRevenue)}", Icons.Default.ShoppingCart, Color(0xFFFF9800), Modifier.weight(1f))
                StatCard("Valor Inventario", "S/ ${String.format("%.2f", totalInventoryValue)}", Icons.Default.Star, Color(0xFF4CAF50), Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Total Productos", products.size.toString(), Icons.Default.List, Color(0xFF2196F3), Modifier.weight(1f))
                StatCard("Stock Crítico", lowStockProducts.size.toString(), Icons.Default.Warning, Color(0xFFF44336), Modifier.weight(1f))
            }
        }

        item {
            Text("Alertas de Stock Bajo (≤ 5 unidades)", fontWeight = FontWeight.Bold, color = Color.Red)
        }

        if (lowStockProducts.isEmpty()) {
            item {
                Text("✅ Todo el stock está al día.", color = Color.Gray, modifier = Modifier.padding(8.dp))
            }
        } else {
            items(lowStockProducts) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(product.name, fontWeight = FontWeight.Bold)
                            Text("Quedan solo ${product.stock} unidades", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = Color.DarkGray)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun PlaceholderView(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = Color.Gray)
    }
}


@Composable
fun AdminProductItem(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val categoryName = mockCategories.find { it.id == product.categoryId }?.name ?: "Sin Cat."
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(60.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(product.price, color = AndesOrange, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = AndesPurple.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = categoryName,
                            fontSize = 9.sp,
                            color = AndesPurple,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
            }
        }
    }
}

@Composable
fun ProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onConfirm: (Map<String, Any>) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(product?.name ?: "") }
    var price by remember { mutableStateOf(product?.price ?: "") }
    var oldPrice by remember { mutableStateOf(product?.oldPrice ?: "") }
    var discount by remember { mutableStateOf(product?.discount ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var stock by remember { mutableStateOf(product?.stock?.toString() ?: "10") }
    var categoryId by remember { mutableStateOf(product?.categoryId?.toString() ?: "1") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var currentImageUrl by remember { mutableStateOf(product?.imageUrl ?: "") }
    var isUploading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AndesOrange,
        unfocusedBorderColor = Color.LightGray,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        focusedLabelColor = AndesOrange,
        unfocusedLabelColor = Color.Gray,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    AlertDialog(
        onDismissRequest = if (!isUploading) onDismiss else ({}),
        containerColor = Color(0xFFF8F9FA),
        title = { 
            Text(
                if (product == null) "Crear Nuevo Producto" else "Editar Producto",
                fontWeight = FontWeight.Black,
                color = AndesPurple,
                fontSize = 22.sp
            ) 
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // Sección de Imagen con feedback
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable(enabled = !isUploading) { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else if (currentImageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = currentImageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AndesOrange, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Toca para subir imagen", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                    
                    if (isUploading) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AndesOrange)
                        }
                    }
                }

                Text("Información Básica", fontWeight = FontWeight.Bold, color = AndesPurple, fontSize = 14.sp)

                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Nombre del Producto") }, 
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                
                OutlinedTextField(
                    value = description, 
                    onValueChange = { description = it }, 
                    label = { Text("Descripción") }, 
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = price, 
                        onValueChange = { price = it }, 
                        label = { Text("Precio (S/)") }, 
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        placeholder = { Text("0.00") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = stock, 
                        onValueChange = { stock = it }, 
                        label = { Text("Stock") }, 
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
                
                Text("Promoción y Categoría", fontWeight = FontWeight.Bold, color = AndesPurple, fontSize = 14.sp)

                // Selector de Categoría con Nombres
                var expanded by remember { mutableStateOf(false) }
                val currentCategory = mockCategories.find { it.id == (categoryId.toIntOrNull() ?: 1) } ?: mockCategories[1]

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentCategory.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría de Destino") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        },
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { expanded = true })

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.7f).background(Color.White)
                    ) {
                        mockCategories.filter { it.id != 0 }.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name, color = Color.Black) },
                                onClick = {
                                    categoryId = category.id.toString()
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = oldPrice, 
                        onValueChange = { oldPrice = it }, 
                        label = { Text("P. Anterior") }, 
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = discount, 
                        onValueChange = { discount = it }, 
                        label = { Text("Dcto %") }, 
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (isUploading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = AndesOrange)
                    Text("Procesando imagen con Cloudinary...", fontSize = 12.sp, color = AndesOrange, modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val onUploadComplete: (String) -> Unit = { url ->
                        val formattedPrice = if (price.startsWith("S/ ")) price else "S/ $price"
                        val formattedOldPrice = if (oldPrice.isNotEmpty() && !oldPrice.startsWith("S/ ")) "S/ $oldPrice" else oldPrice
                        
                        val map = mutableMapOf<String, Any>(
                            "name" to name,
                            "price" to formattedPrice,
                            "oldPrice" to formattedOldPrice,
                            "discount" to discount,
                            "description" to description,
                            "stock" to (stock.toIntOrNull() ?: 0),
                            "categoryId" to (categoryId.toIntOrNull() ?: 1),
                            "imageUrl" to url,
                            "rating" to (product?.rating ?: 4.8f),
                            "reviews" to (product?.reviews ?: "1.2k")
                        )
                        onConfirm(map)
                    }

                    if (imageUri != null) {
                        isUploading = true
                        CloudinaryHelper.uploadImage(imageUri!!, 
                            onSuccess = { url -> onUploadComplete(url) },
                            onError = { error -> 
                                isUploading = false
                                android.widget.Toast.makeText(context, "Error Cloudinary: $error", android.widget.Toast.LENGTH_LONG).show()
                            }
                        )
                    } else if (currentImageUrl.isNotEmpty()) {
                        onUploadComplete(currentImageUrl)
                    } else {
                        android.widget.Toast.makeText(context, "Por favor selecciona una imagen", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = !isUploading && name.isNotEmpty() && price.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (product == null) "PUBLICAR PRODUCTO" else "GUARDAR CAMBIOS", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isUploading) { 
                Text("CANCELAR", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        }
    )
}

