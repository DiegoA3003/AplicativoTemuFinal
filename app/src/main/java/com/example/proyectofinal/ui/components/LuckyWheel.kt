package com.example.proyectofinal.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.proyectofinal.ui.theme.AndesOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun LuckyWheelDialog(
    onDismiss: () -> Unit,
    onDiscountWon: (Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var rotation by remember { mutableStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonDiscount by remember { mutableStateOf<Int?>(null) }
    
    val prizes = listOf(10, 20, 5, 50, 15, 90, 30, 0)
    val colors = listOf(
        Color(0xFFFF5722), Color(0xFFFF9800), Color(0xFFFFC107), Color(0xFFFFEB3B),
        Color(0xFFCDDC39), Color(0xFF8BC34A), Color(0xFF4CAF50), Color(0xFF009688)
    )

    Dialog(onDismissRequest = { if (!isSpinning) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡GIRA Y GANA!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = AndesOrange
                )
                Text(
                    text = "Prueba tu suerte para obtener un descuento extra",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(contentAlignment = Alignment.Center) {
                    // La Ruleta
                    Canvas(modifier = Modifier
                        .size(250.dp)
                        .rotate(rotation)) {
                        val canvasSize = size.minDimension
                        val sweepAngle = 360f / prizes.size
                        
                        for (i in prizes.indices) {
                            drawArc(
                                color = colors[i],
                                startAngle = i * sweepAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = Size(canvasSize, canvasSize)
                            )
                        }
                        
                        // Bordes
                        drawCircle(
                            color = Color.White,
                            radius = canvasSize / 2,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }

                    // Marcador central (Flecha)
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val path = Path().apply {
                            moveTo(size.width / 2, 0f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(path, Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (wonDiscount != null) {
                    Text(
                        text = if (wonDiscount!! > 0) "¡GANASTE $wonDiscount%!" else "Casi... ¡Intenta luego!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (wonDiscount!! > 0) Color(0xFF4CAF50) else Color.Red
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onDiscountWon(wonDiscount!!); onDismiss() },
                        colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text("Reclamar Premio")
                    }
                } else {
                    Button(
                        onClick = {
                            if (!isSpinning) {
                                isSpinning = true
                                scope.launch {
                                    val randomRotation = (1000..3000).random().toFloat()
                                    val anim = Animatable(rotation)
                                    anim.animateTo(
                                        targetValue = rotation + randomRotation,
                                        animationSpec = tween(durationMillis = 3000, easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f))
                                    ) {
                                        rotation = value
                                    }
                                    
                                    // Calcular premio basado en la rotación final
                                    val finalRotation = (rotation % 360f + 360f) % 360f
                                    val prizeIndex = (((360f - finalRotation) % 360f) / (360f / prizes.size)).toInt()
                                    wonDiscount = prizes[prizeIndex]
                                    isSpinning = false
                                }
                            }
                        },
                        enabled = !isSpinning,
                        colors = ButtonDefaults.buttonColors(containerColor = AndesOrange),
                        shape = RoundedCornerShape(25.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(if (isSpinning) "Girando..." else "GIRAR AHORA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
