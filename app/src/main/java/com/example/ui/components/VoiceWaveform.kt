package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NixoxCyan
import com.example.ui.theme.NixoxViolet

@Composable
fun VoiceWaveformPlayer(
    durationSeconds: Int = 14,
    isFromMe: Boolean = true,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "audio_anim")
    val waveFactor by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_height"
    )

    val waveHeights = listOf(
        0.35f, 0.65f, 0.9f, 0.45f, 0.8f, 1.0f, 0.6f, 0.75f, 0.4f, 0.85f,
        0.55f, 0.95f, 0.7f, 0.5f, 0.8f, 0.35f, 0.6f, 0.9f, 0.45f, 0.3f
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFromMe) NixoxViolet.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.25f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isFromMe) Color.White else NixoxCyan)
                .clickable { isPlaying = !isPlaying },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = if (isFromMe) NixoxViolet else Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Waveform Bars
        Row(
            modifier = Modifier
                .height(28.dp)
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            waveHeights.forEachIndexed { index, baseHeight ->
                val dynamicHeight = if (isPlaying) {
                    (baseHeight * (if (index % 2 == 0) waveFactor else (1.4f - waveFactor))).coerceIn(0.2f, 1.0f)
                } else {
                    baseHeight
                }

                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight(dynamicHeight)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index < (waveHeights.size * 0.4f) || isPlaying) {
                                if (isFromMe) Color.White else NixoxCyan
                            } else {
                                Color.White.copy(alpha = 0.35f)
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "0:${durationSeconds.coerceAtLeast(5)}",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}
