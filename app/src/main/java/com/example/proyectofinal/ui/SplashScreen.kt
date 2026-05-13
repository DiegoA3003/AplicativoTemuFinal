package com.example.proyectofinal.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.proyectofinal.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2500)
        onTimeout()
    }

    // He ajustado el color al tono exacto del fondo de tu imagen (un azul marino muy oscuro)
    // para que el "cuadro" desaparezca por completo.
    val backgroundExactColor = Color(0xFF05051E) 

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundExactColor),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_andes),
            contentDescription = "Logo AndesShop",
            modifier = Modifier.fillMaxSize(),
            // Usamos Fit para que el logo no se deforme, pero el fondo del Box
            // ahora tiene el mismo color que el fondo de tu imagen.
            contentScale = ContentScale.Fit
        )
    }
}
