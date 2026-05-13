package com.example.proyectofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.proyectofinal.data.SessionManager
import com.example.proyectofinal.ui.*
import com.example.proyectofinal.ui.theme.ProyectoFinalTheme
import com.example.proyectofinal.utils.CloudinaryHelper
import kotlinx.coroutines.launch

enum class AppScreen {
    Splash, Showcase, Login, RegisterDetails, ProductDetail, Cart, Profile, Categories, AdminPanel
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CloudinaryHelper.init(this)
        enableEdgeToEdge()
        setContent {
            ProyectoFinalTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val scope = rememberCoroutineScope()
                
                var currentScreen by remember { mutableStateOf(AppScreen.Splash) }
                var selectedProduct by remember { mutableStateOf<Product?>(null) }
                var isLoggedIn by remember { mutableStateOf(sessionManager.isLoggedIn()) }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            AppScreen.Splash -> {
                                SplashScreen(onTimeout = {
                                    currentScreen = AppScreen.Showcase
                                })
                            }
                            AppScreen.Showcase -> {
                                ProductShowcaseScreen(
                                    isLoggedIn = isLoggedIn,
                                    onLoginClick = { currentScreen = AppScreen.Login },
                                    onProductClick = { product ->
                                        selectedProduct = product
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onNavigate = { screen: AppScreen -> currentScreen = screen }
                                )
                            }
                            AppScreen.Login -> {
                                LoginScreen(
                                    onBackClick = { currentScreen = AppScreen.Showcase },
                                    onRegisterClick = { currentScreen = AppScreen.RegisterDetails },
                                    onLoginSuccess = { email: String, password: String ->
                                        scope.launch {
                                            if (email == "administrador@andes.com" && password == "admin123.-") {
                                                sessionManager.saveUser(email, "Administrador", "admin")
                                                isLoggedIn = true
                                                currentScreen = AppScreen.AdminPanel
                                            } else {
                                                val userData = com.example.proyectofinal.utils.FirestoreHelper.getUserData(email)
                                                val name = userData?.get("name") ?: "Usuario"
                                                sessionManager.saveUser(email, name, "email")
                                                isLoggedIn = true
                                                currentScreen = AppScreen.Showcase
                                            }
                                        }
                                    },
                                    onSocialLogin = { method: String ->
                                        sessionManager.saveUser("$method@social.com", "Usuario $method", method)
                                        isLoggedIn = true
                                        currentScreen = AppScreen.Showcase
                                    }
                                )
                            }
                            AppScreen.RegisterDetails -> {
                                RegisterDetailsScreen(
                                    onBackClick = { currentScreen = AppScreen.Login },
                                    onFinishRegistration = { name: String, email: String, phone: String ->
                                        sessionManager.saveUser(email, name, "email")
                                        isLoggedIn = true
                                        currentScreen = AppScreen.Showcase
                                    }
                                )
                            }
                            AppScreen.ProductDetail -> {
                                selectedProduct?.let { product ->
                                    ProductDetailScreen(
                                        product = product,
                                        isLoggedIn = isLoggedIn,
                                        onBackClick = { currentScreen = AppScreen.Showcase },
                                        onRequireLogin = { currentScreen = AppScreen.Login }
                                    )
                                }
                            }
                            AppScreen.Cart -> {
                                val cartItems by com.example.proyectofinal.utils.CartManager.cartItems.collectAsState()
                                val scope = rememberCoroutineScope()
                                
                                CartScreen(
                                    onBackClick = { currentScreen = AppScreen.Showcase },
                                    onCheckoutClick = {
                                        scope.launch {
                                            val userEmail = sessionManager.getUserEmail()
                                            val total = com.example.proyectofinal.utils.CartManager.getTotal()
                                            
                                            val orderItems = cartItems.map { (product, qty) ->
                                                com.example.proyectofinal.utils.OrderItem(
                                                    productId = product.id,
                                                    productName = product.name,
                                                    quantity = qty,
                                                    price = product.price
                                                )
                                            }

                                            val newOrder = com.example.proyectofinal.utils.Order(
                                                id = "", // Firestore generará el ID
                                                userEmail = userEmail,
                                                items = orderItems,
                                                total = total,
                                                status = "Pendiente",
                                                timestamp = System.currentTimeMillis()
                                            )

                                            val success = com.example.proyectofinal.utils.FirestoreHelper.addOrder(newOrder)
                                            if (success) {
                                                com.example.proyectofinal.utils.CartManager.clearCart()
                                                android.widget.Toast.makeText(context, "¡Pedido realizado con éxito!", android.widget.Toast.LENGTH_LONG).show()
                                                currentScreen = AppScreen.Showcase
                                            } else {
                                                android.widget.Toast.makeText(context, "Error al procesar el pedido", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onNavigate = { screen: AppScreen -> currentScreen = screen }
                                )
                            }
                            AppScreen.Profile -> {
                                ProfileScreen(
                                    onBackClick = { currentScreen = AppScreen.Showcase },
                                    onLogout = {
                                        isLoggedIn = false
                                        currentScreen = AppScreen.Showcase
                                    },
                                    onNavigate = { screen: AppScreen -> currentScreen = screen },
                                    onProductClick = { product ->
                                        selectedProduct = product
                                        currentScreen = AppScreen.ProductDetail
                                    }
                                )
                            }
                            AppScreen.Categories -> {
                                CategoriesScreen(
                                    onBackClick = { currentScreen = AppScreen.Showcase },
                                    onProductClick = { product ->
                                        selectedProduct = product
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onNavigate = { screen: AppScreen -> currentScreen = screen }
                                )
                            }
                            AppScreen.AdminPanel -> {
                                AdminPanelScreen(
                                    onLogout = {
                                        sessionManager.logout()
                                        isLoggedIn = false
                                        currentScreen = AppScreen.Showcase
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
