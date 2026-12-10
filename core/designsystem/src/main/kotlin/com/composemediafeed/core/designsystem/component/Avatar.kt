package com.composemediafeed.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composemediafeed.core.designsystem.theme.CmfTheme

private val AvatarPalettes = listOf(
    Color(0xFFFFB199) to Color(0xFFFF6B4A),
    Color(0xFFFFE3A3) to Color(0xFFF2A93B),
    Color(0xFFA9E8DF) to Color(0xFF3FA99B),
    Color(0xFFC9D6FF) to Color(0xFF7D95E8),
    Color(0xFFF3C6E5) to Color(0xFFCF7DB5),
)

/** Avatar decorativo: iniciales sobre un degradado estable para cada [name]. */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val (start, end) = AvatarPalettes[Math.floorMod(name.hashCode(), AvatarPalettes.size)]
    val fontSize = with(LocalDensity.current) { (size * 0.38f).toSp() }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(start, end)))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(initialsOf(name), color = Color(0xFF1B1210), fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}

internal fun initialsOf(name: String): String =
    name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

@Preview
@Composable
private fun AvatarPreview() = CmfTheme { Avatar("Nora Vidal") }
