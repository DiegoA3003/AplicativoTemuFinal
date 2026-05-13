package com.example.proyectofinal.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.R
import com.example.proyectofinal.ui.theme.AndesOrange
import com.example.proyectofinal.utils.FirestoreHelper
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onLoginSuccess: (String, String) -> Unit,
    onSocialLogin: (String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    var isLoading by remember { mutableStateOf(false) }
    
    // Estados para controlar el flujo de pantallas
    var isTwoFactorStage by remember { mutableStateOf(false) }
    var isSocialRegisterStage by remember { mutableStateOf(false) }
    
    var pendingLoginMethod by remember { mutableStateOf<String?>(null) }
    var twoFactorCode by remember { mutableStateOf("") }
    var expectedCode by remember { mutableStateOf("") }
    var userPhone by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Datos para el registro social rápido
    var socialEmail by remember { mutableStateOf("") }
    var socialPassword by remember { mutableStateOf("") }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    
    BackHandler(onBack = {
        when {
            isTwoFactorStage -> { isTwoFactorStage = false; errorMsg = null }
            isSocialRegisterStage -> { isSocialRegisterStage = false; errorMsg = null }
            else -> onBackClick()
        }
    })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        IconButton(
            onClick = {
                when {
                    isTwoFactorStage -> isTwoFactorStage = false
                    isSocialRegisterStage -> isSocialRegisterStage = false
                    else -> onBackClick()
                }
                errorMsg = null
            },
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_andes),
                contentDescription = "Logo AndesShop",
                modifier = Modifier
                    .size(100.dp)
                    .padding(bottom = 16.dp),
                contentScale = ContentScale.Fit
            )

            val title = when {
                isTwoFactorStage -> "Verificación 2FA"
                isSocialRegisterStage -> "Completar Registro"
                else -> "Bienvenido a AndesShop"
            }

            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color.Black
            )
            
            val subtitle = when {
                isTwoFactorStage -> {
                    val displayPhone = if (userPhone.length >= 4) "******${userPhone.takeLast(4)}" else "vinculado"
                    "Hemos enviado un código al celular $displayPhone"
                }
                isSocialRegisterStage -> "Vinculando tu cuenta de $pendingLoginMethod"
                else -> "Inicia sesión para continuar comprando"
            }

            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            // Lógica de qué campos mostrar
            when {
                isTwoFactorStage -> {
                    OutlinedTextField(
                        value = twoFactorCode,
                        onValueChange = { if (it.length <= 4) twoFactorCode = it; errorMsg = null },
                        label = { Text("Código de 4 dígitos") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = AndesOrange,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true,
                        placeholder = { Text("0000") }
                    )
                }
                isSocialRegisterStage -> {
                    OutlinedTextField(
                        value = socialEmail,
                        onValueChange = { socialEmail = it; errorMsg = null },
                        label = { Text("Correo electrónico") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = AndesOrange,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = AndesOrange) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = socialPassword,
                        onValueChange = { socialPassword = it; errorMsg = null },
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = AndesOrange,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = AndesOrange) }
                    )
                }
                else -> {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMsg = null },
                        label = { Text("Email o teléfono") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = AndesOrange,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndesOrange,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = AndesOrange,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true
                    )
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    when {
                        isTwoFactorStage -> {
                            if (twoFactorCode == expectedCode) {
                                if (pendingLoginMethod == null) onLoginSuccess(email, password) else onSocialLogin(pendingLoginMethod!!)
                            } else {
                                errorMsg = "Código incorrecto. Intenta de nuevo."
                            }
                        }
                        isSocialRegisterStage -> {
                            if (socialEmail.isBlank() || socialPassword.isBlank()) {
                                errorMsg = "Por favor completa tus datos"
                            } else {
                                isLoading = true
                                scope.launch {
                                    val userData = FirestoreHelper.getUserData(socialEmail)
                                    userPhone = userData?.get("phone") ?: ""
                                    expectedCode = (1000..9999).random().toString()
                                    Toast.makeText(context, "MENSAJE RECIBIDO: Tu código es $expectedCode", Toast.LENGTH_LONG).show()
                                    isLoading = false
                                    isSocialRegisterStage = false
                                    isTwoFactorStage = true
                                }
                            }
                        }
                        else -> {
                            if (email.isEmpty() || password.isEmpty()) {
                                errorMsg = "Por favor completa todos los campos"
                            } else if (email == "administrador@andes.com" && password == "admin123.-") {
                                onLoginSuccess(email, password)
                            } else {
                                isLoading = true
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            scope.launch {
                                                val userData = FirestoreHelper.getUserData(email)
                                                userPhone = userData?.get("phone") ?: ""
                                                expectedCode = (1000..9999).random().toString()
                                                Toast.makeText(context, "MENSAJE RECIBIDO: Tu código es $expectedCode", Toast.LENGTH_LONG).show()
                                                isLoading = false
                                                isTwoFactorStage = true
                                            }
                                        } else {
                                            isLoading = false
                                            errorMsg = task.exception?.message ?: "Error al iniciar sesión"
                                        }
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
                    val btnText = when {
                        isTwoFactorStage -> "Verificar y Entrar"
                        isSocialRegisterStage -> "Continuar"
                        else -> "Iniciar Sesión"
                    }
                    Text(text = btnText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (!isTwoFactorStage && !isSocialRegisterStage) {
                Spacer(modifier = Modifier.height(32.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 16.dp)) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFEEEEEE))
                    Text(" O regístrate con ", modifier = Modifier.padding(horizontal = 16.dp), color = Color.Gray, fontSize = 12.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFEEEEEE))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SocialLoginButton(R.drawable.google) { 
                        pendingLoginMethod = "Google"; isSocialRegisterStage = true 
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    SocialLoginButton(R.drawable.facebook) { 
                        pendingLoginMethod = "Facebook"; isSocialRegisterStage = true 
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    SocialLoginButton(R.drawable.correo) { 
                        pendingLoginMethod = "Correo"; isSocialRegisterStage = true 
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Row {
                    Text("¿Eres nuevo? ", color = Color.Gray)
                    Text(
                        text = "Regístrate aquí",
                        color = AndesOrange,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onRegisterClick() }
                    )
                }

            }
        }
    }
}

@Composable
fun SocialLoginButton(iconRes: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}
