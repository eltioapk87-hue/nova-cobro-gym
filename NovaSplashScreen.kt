package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaCyanGlow
import com.example.ui.theme.NovaDeepElectric
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaMidnightDark
import com.example.ui.theme.NovaNavyHighlight
import com.example.ui.theme.NovaShimmerEnd
import com.example.ui.theme.NovaShimmerMid
import com.example.ui.theme.NovaShimmerStart
import com.example.ui.theme.NovaSilverMetallic
import com.example.ui.theme.NovaSilverMuted
import com.example.ui.theme.NovaSilverPure
import kotlinx.coroutines.delay

@Composable
fun NovaSplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(0.7f) }
    val alphaAnim = remember { Animatable(0f) }
    val ringRotation = remember { Animatable(0f) }

    // Infinite Silver Light Shimmer Effect
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer_silver")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    LaunchedEffect(Unit) {
        // Entrance animation
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(600, easing = FastOutSlowInEasing)
        )
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(700, easing = FastOutSlowInEasing)
        )
        ringRotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(1600, easing = LinearEasing)
        )
        // Hold on splash then transition to main dashboard
        delay(1800)
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(400, easing = FastOutSlowInEasing)
        )
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0F254A), // Electric deep blue center
                        Color(0xFF0A192F), // Navy
                        NovaMidnightDark   // Deep black edge
                    ),
                    radius = 1200f
                )
            )
            .clickable { onSplashFinished() }
            .testTag("nova_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background glowing particle rays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NovaCyanGlow.copy(alpha = 0.15f * haloPulse),
                        NovaElectricBlue.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.width * 0.65f * haloPulse
                ),
                center = center,
                radius = size.width * 0.65f * haloPulse
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .padding(32.dp)
        ) {
            // Modern Emblem with circular rotating silver light orbit
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(140.dp)
            ) {
                // Silver Light Orbit Circle (Sweeping around logo)
                Canvas(modifier = Modifier.size(136.dp)) {
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            NovaElectricBlue.copy(alpha = 0.4f),
                            NovaSilverMetallic,
                            Color.White,
                            NovaCyanGlow,
                            Color.Transparent
                        )
                    )
                    rotate(ringRotation.value) {
                        drawCircle(
                            brush = sweepBrush,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Inner Modern Crest Card
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFF0D1E38),
                    shadowElevation = 16.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.6f),
                                NovaElectricBlue,
                                Color(0xFF1E3A5F)
                            )
                        )
                    ),
                    modifier = Modifier.size(100.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.nova_cobro_icon_1788034513146),
                            contentDescription = "Logo Nova Cobro",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Shimmering Bluish Light Sweep Title: NOVA COBRO
            Box(contentAlignment = Alignment.Center) {
                // Dynamic Elegant Bluish Shimmer Brush: NOVA -> COBRO
                val blueShimmerBrush = Brush.linearGradient(
                    colors = listOf(
                        NovaSilverPure,
                        NovaSilverMetallic,
                        NovaDeepElectric,
                        NovaElectricBlue,
                        NovaBrightBlue,
                        NovaCyanGlow,
                        Color.White,
                        NovaCyanGlow,
                        NovaBrightBlue,
                        NovaElectricBlue,
                        NovaSilverMetallic,
                        NovaSilverPure
                    ),
                    start = Offset(shimmerOffset, 0f),
                    end = Offset(shimmerOffset + 260f, 0f)
                )

                Text(
                    text = "NOVA COBRO",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        letterSpacing = 4.sp,
                        brush = blueShimmerBrush,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.testTag("splash_title_nova_cobro")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle with Gym Management focus
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = NovaCyanGlow,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "GESTIÓN & COBROS DE GIMNASIO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        fontSize = 11.sp
                    ),
                    color = NovaSilverMetallic
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Subtle pulsing indicator
            Surface(
                shape = CircleShape,
                color = NovaNavyHighlight.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(1.dp, NovaSilverMuted.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NovaBrightBlue)
                    )
                    Text(
                        text = "Iniciando sistema...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = NovaSilverMuted
                    )
                }
            }
        }
    }
}
