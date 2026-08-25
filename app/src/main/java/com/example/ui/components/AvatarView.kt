package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NixoxCyan
import com.example.ui.theme.NixoxGreen
import com.example.ui.theme.NixoxPink
import com.example.ui.theme.NixoxViolet

@Composable
fun AvatarView(
    name: String,
    avatarIndex: Int = 0,
    avatarUri: String? = null,
    avatarBitmap: Bitmap? = null,
    size: Dp = 48.dp,
    hasStory: Boolean = false,
    isStoryViewed: Boolean = false,
    isOnline: Boolean = false,
    showOnlineBadge: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val color = AvatarColors.getOrElse(avatarIndex % AvatarColors.size) { NixoxViolet }
    val initials = name.trim().split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .ifBlank { "N" }
        .uppercase()

    val infiniteTransition = rememberInfiniteTransition(label = "story_ring")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Story ring border
        if (hasStory) {
            val storyGradient = if (isStoryViewed) {
                Brush.sweepGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
            } else {
                Brush.sweepGradient(listOf(NixoxPink, NixoxViolet, NixoxCyan, NixoxPink))
            }
            
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .drawBehind {
                        drawCircle(
                            brush = storyGradient,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
            )
        }

        // Inner Avatar Circle
        val innerPadding = if (hasStory) 4.dp else 0.dp
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(innerPadding)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            color,
                            color.copy(alpha = 0.7f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (avatarBitmap != null) {
                Image(
                    bitmap = avatarBitmap.asImageBitmap(),
                    contentDescription = name,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = name,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = (size.value * 0.38f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Online Status Dot
        if (showOnlineBadge && isOnline) {
            Box(
                modifier = Modifier
                    .size((size.value * 0.28f).dp.coerceIn(10.dp, 16.dp))
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .clip(CircleShape)
                    .background(DarkSurface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(NixoxGreen)
            )
        }
    }
}
