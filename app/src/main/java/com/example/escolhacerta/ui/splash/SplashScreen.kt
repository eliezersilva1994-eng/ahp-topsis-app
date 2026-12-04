
package com.example.escolhacerta.ui.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        repeat(100) {
            delay(20)
            progress = (it + 1) / 100f
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.40f)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.88f)

                cubicTo(
                    size.width * 0.65f,
                    size.height * 1.15f,
                    size.width * 0.35f,
                    size.height * 0.75f,
                    0f,
                    size.height
                )

                close()
            }

            drawPath(path, color = Primary)

            drawCircle(
                color = Surface.copy(alpha = 0.05f),
                radius = size.width * 0.24f,
                center = Offset(
                    size.width * 0.85f,
                    size.height * 0.18f
                )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Surface(
                modifier = Modifier.size(96.dp),
                shape = RoundedCornerShape(24.dp),
                color = Surface
            ) {
                Canvas(
                    modifier = Modifier.padding(20.dp)
                ) {
                    val barWidth = size.width * 0.20f

                    drawRoundRect(
                        color = Primary,
                        topLeft = Offset(0f, size.height * 0.55f),
                        size = Size(barWidth, size.height * 0.45f),
                        cornerRadius = CornerRadius(8f)
                    )

                    drawRoundRect(
                        color = Secondary,
                        topLeft = Offset(size.width * 0.40f, size.height * 0.25f),
                        size = Size(barWidth, size.height * 0.75f),
                        cornerRadius = CornerRadius(8f)
                    )

                    drawRoundRect(
                        color = Primary,
                        topLeft = Offset(size.width * 0.80f, size.height * 0.40f),
                        size = Size(barWidth, size.height * 0.60f),
                        cornerRadius = CornerRadius(8f)
                    )

                    drawCircle(
                        color = Secondary,
                        radius = barWidth / 2,
                        center = Offset(
                            size.width * 0.50f,
                            size.height * 0.08f
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Escolha Certa",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Compare. Pondere. Decida.",
                color = Secondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Avaliação multicritério com AHP-TOPSIS",
                color = TextPrimary.copy(alpha = 0.65f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.width(120.dp),
                color = Secondary,
                trackColor = Primary.copy(alpha = 0.15f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "UFU · FACOM · 2026",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary.copy(alpha = 0.5f)
            )
        }
    }
}


