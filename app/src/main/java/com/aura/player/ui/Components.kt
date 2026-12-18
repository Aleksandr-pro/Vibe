package com.aura.player.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.player.data.Track

fun fmtTime(sec: Float): String {
    val s = sec.toInt().coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}

private fun coverBrush(key: String): Brush = when (key) {
    "tokyo" -> Brush.linearGradient(listOf(Color(0xFFFF6B4A), Color(0xFFA78BFA)))
    "lofi" -> Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFFF6B4A)))
    "moon" -> Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFF38BDF8)))
    "sunset" -> Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFFB7185)))
    "waves" -> Brush.linearGradient(listOf(Color(0xFF2DD4BF), Color(0xFF38BDF8)))
    "retro" -> Brush.linearGradient(listOf(Color(0xFFF472B6), Color(0xFFF59E0B)))
    "wind" -> Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF2DD4BF)))
    "rain" -> Brush.linearGradient(listOf(Color(0xFF635B74), Color(0xFF2DD4BF)))
    else -> Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFFFF6B4A)))
}

/** Обложка: URL (онлайн-треки) грузится через Coil, иначе — градиент по ключу. */
@Composable
fun CoverArt(key: String, size: Dp, modifier: Modifier = Modifier) {
    if (key.startsWith("http")) {
        AsyncImage(
            model = key,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.14f))
                .background(Color.White.copy(alpha = 0.05f))
        )
        return
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.14f))
            .background(coverBrush(key)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(size * 0.45f)
        )
    }
}

/** Анимированные столбики-визуализатор (.eq-bars из шаблона). */
@Composable
fun EqBars(modifier: Modifier = Modifier, color: Color = LocalPalette.current.accent) {
    val transition = rememberInfiniteTransition(label = "eq")
    val p0 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Reverse),
        label = "e0"
    )
    val p1 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850, delayMillis = 200, easing = LinearEasing), RepeatMode.Reverse),
        label = "e1"
    )
    val p2 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850, delayMillis = 400, easing = LinearEasing), RepeatMode.Reverse),
        label = "e2"
    )
    Row(
        modifier = modifier.height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(p0, p1, p2).forEach { p ->
            Box(
                Modifier
                    .width(2.5.dp)
                    .height((3 + 9 * p).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.accentSoft else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) p.accent else p.line,
                shape = RoundedCornerShape(999.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            color = if (selected) p.text else p.text2,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** Строка трека (аналог renderTrackRow). */
@Composable
fun TrackRow(
    track: Track,
    playing: Boolean,
    liked: Boolean,
    onClick: () -> Unit,
    onLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (playing) p.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CoverArt(track.cover, 44.dp)
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                color = p.text,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${track.artist} • ${track.album}",
                color = p.text3,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (playing) {
            EqBars(color = p.accent)
        } else {
            Text(fmtTime(track.duration.toFloat()), color = p.text3, fontSize = 11.sp)
        }
        Icon(
            imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = "like",
            tint = if (liked) p.accent else p.text3,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(onClick = onLike)
                .padding(5.dp)
        )
    }
}

/** Тонкий ползунок перемотки (slim-range). */
@Composable
fun SlimSlider(value: Float, onSeek: (Float) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Slider(
        value = value,
        onValueChange = onSeek,
        modifier = modifier.height(24.dp),
        colors = SliderDefaults.colors(
            thumbColor = p.text,
            activeTrackColor = p.text,
            inactiveTrackColor = p.text.copy(alpha = 0.14f)
        )
    )
}

/** Кнопка play/pause в стиле accent-play. */
@Composable
fun PlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(p.accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = "play",
            tint = p.onAccent,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = LocalPalette.current.text3,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )
}

@Composable
fun EmptyBox(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        Text(text, color = LocalPalette.current.text3, fontSize = 13.sp)
    }
}
