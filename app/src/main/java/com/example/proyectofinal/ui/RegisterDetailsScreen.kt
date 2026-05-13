@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.proyectofinal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.utils.FirestoreHelper
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.proyectofinal.ui.components.LuckyWheelDialog
import com.example.proyectofinal.data.SessionManager
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.*
import kotlinx.coroutines.delay
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.ui.theme.AndesPurple

@Composable
fun RegisterDetailsScreen(onBackClick: () -> Unit, onFinishRegistration: (String, String, String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = FirebaseAuth.getInstance()
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Estados para 2FA
    var isTwoFactorStage by remember { mutableStateOf(false) }
    var twoFactorCode by remember { mutableStateOf("") }
    var expectedCode by remember { mutableStateOf("") }
    var showNotification by remember { mutableStateOf(false) }

    // Auto-ocultar la notificación después de 8 segundos
    LaunchedEffect(showNotification) {
        if (showNotification) {
            delay(8000)
            showNotification = false
        }
    }
    
    // Estado para la Ruleta
    var showLuckyWheel by remember { mutableStateOf(false) }
    val sessionManager = remember { SessionManager(context) }

    if (showLuckyWheel) {
        LuckyWheelDialog(
            onDismiss = { 
                onFinishRegistration(name, email, phone) 
            },
            onDiscountWon = { discount ->
                sessionManager.saveDiscount(discount)
                Toast.makeText(context, "¡Cupón de $discount% guardado!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    BackHandler(onBack = {
        if (isTwoFactorStage) {
            isTwoFactorStage = false
            error = null
        } else {
            onBackClick()
        }
    })

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            text = if (isTwoFactorStage) "Verificación de Seguridad" else "Crea tu cuenta", 
                            fontWeight = FontWeight.ExtraBold
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (isTwoFactorStage) {
                                isTwoFactorStage = false
                                error = null
                            } else {
                                onBackClick()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color.Black
                    )
                )
                // Notificación flotante tipo "Push"
                AnimatedVisibility(
                    visible = showNotification && isTwoFactorStage,
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
                ) {
                    Surface(
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        shape = RoundedCornerShape(24.dp), // Forma de píldora
                        shadowElevation = 10.dp,
                        onClick = { showNotification = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFE3F2FD), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Notifications, 
                                    contentDescription = null, 
                                    tint = Color(0xFF1976D2),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Mensaje de Seguridad",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Tu código es: $expectedCode",
                                    fontSize = 16.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isTwoFactorStage) {
                Surface(
                    color = AndesOrange.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AndesOrange)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Regístrate ahora y obtén un cupón de 90% de descuento en tu primera compra.",
                            fontSize = 12.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                RegistrationField(value = name, onValueChange = { name = it; error = null }, label = "Nombre completo", icon = Icons.Default.Person)
                RegistrationField(value = phone, onValueChange = { phone = it; error = null }, label = "Número de celular", icon = Icons.Default.Phone)
                RegistrationField(value = email, onValueChange = { email = it; error = null }, label = "Correo electrónico", icon = Icons.Default.Email)
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AndesOrange) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    shape = RoundedCornerShape(8.dp),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndesOrange,
                        focusedLabelColor = AndesOrange,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            } else {
                Text(
                    text = "Verificación 2FA",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Ingresa el código que acabamos de enviar al número $phone",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                OutlinedTextField(
                    value = twoFactorCode,
                    onValueChange = { if (it.length <= 4) twoFactorCode = it; error = null },
                    label = { Text("Código de 4 dígitos") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndesOrange,
                        focusedLabelColor = AndesOrange,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    singleLine = true,
                    placeholder = { Text("0000") }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (error != null) {
                Text(
                    text = error!!,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 16.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isTwoFactorStage) {
                        if (twoFactorCode == expectedCode) {
                            showLuckyWheel = true
                        } else {
                            error = "Código incorrecto. Intenta de nuevo."
                        }
                    } else {
                        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                            error = "Por favor, completa todos los campos"
                        } else if (!email.contains("@")) {
                            error = "Ingresa un correo electrónico válido"
                        } else if (password.length < 6) {
                            error = "La contraseña debe tener al menos 6 caracteres"
                        } else {
                            isLoading = true
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val uid = task.result?.user?.uid ?: ""
                                        scope.launch {
                                            val success = FirestoreHelper.saveUserToFirestore(uid, name, phone, email)
                                            isLoading = false
                                            if (success) {
                                                expectedCode = (1000..9999).random().toString()
                                                isTwoFactorStage = true
                                                showNotification = true
                                            } else {
                                                error = "Error al guardar perfil. Intenta de nuevo."
                                            }
                                        }
                                    } else {
                                        isLoading = false
                                        error = task.exception?.message ?: "Error al registrar"
                                    }
                                }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AndesOrange)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    val btnText = if (isTwoFactorStage) "Verificar Código" else "Crear Cuenta Gratis"
                    Text(btnText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Al registrarte, aceptas nuestros Términos y Condiciones",
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun RegistrationField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = AndesOrange) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AndesOrange,
            focusedLabelColor = AndesOrange,
            unfocusedBorderColor = Color.LightGray,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}
