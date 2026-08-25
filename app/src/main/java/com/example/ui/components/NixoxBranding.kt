package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NixoxCyan
import com.example.ui.theme.NixoxGradientAccent
import com.example.ui.theme.NixoxGradientPrimary
import com.example.ui.theme.NixoxPink
import com.example.ui.theme.NixoxViolet
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NixoxAnimatedLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    showGlow: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nixox_anim")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (showGlow) {
            // Ambient Neon Aura
            Box(
                modifier = Modifier
                    .size(size * 1.15f)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NixoxViolet.copy(alpha = glowAlpha),
                                NixoxPink.copy(alpha = glowAlpha * 0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Animated Rotating Cyber Geometric Ring
        Canvas(
            modifier = Modifier
                .size(size * 0.95f)
                .rotate(rotation)
        ) {
            val strokeWidth = 3.5.dp.toPx()
            val radius = (this.size.minDimension - strokeWidth) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        NixoxViolet,
                        NixoxCyan,
                        NixoxPink,
                        NixoxViolet
                    )
                ),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Accent node dots on the ring
            for (i in 0 until 4) {
                val angle = Math.toRadians((i * 90.0))
                val dotX = center.x + radius * cos(angle).toFloat()
                val dotY = center.y + radius * sin(angle).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }
        }

        // Counter-rotating Inner Hex/Diamond Core
        Canvas(
            modifier = Modifier
                .size(size * 0.7f)
                .rotate(-rotation * 1.5f)
                .scale(pulseScale)
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val w = this.size.width * 0.45f

            val path = Path().apply {
                moveTo(center.x, center.y - w)
                lineTo(center.x + w, center.y)
                lineTo(center.x, center.y + w)
                lineTo(center.x - w, center.y)
                close()
            }

            drawPath(
                path = path,
                brush = Brush.linearGradient(listOf(NixoxCyan, NixoxViolet)),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Central "N" Emblem
        Text(
            text = "N",
            fontSize = (size.value * 0.38f).sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.SansSerif,
            color = Color.White
        )
    }
}

@Composable
fun NixoxHeaderBrand(
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nixox_header")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "header_glow"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NixoxAnimatedLogo(
            size = if (isCompact) 36.dp else 46.dp,
            showGlow = true
        )
        
        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NIX",
                    fontSize = if (isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "OX",
                    fontSize = if (isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    color = NixoxCyan.copy(alpha = glowAlpha),
                    letterSpacing = 1.5.sp
                )
                
                Spacer(modifier = Modifier.width(6.dp))
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(NixoxPink)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "LIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (!isCompact) {
                Text(
                    text = "NEXT-GEN DIRECT MESSAGING",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = NixoxCyan.copy(alpha = 0.8f),
                    letterSpacing = 1.8.sp
                )
            }
        }
    }
}
