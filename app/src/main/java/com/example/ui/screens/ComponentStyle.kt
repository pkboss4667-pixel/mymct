package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Gradient Palette for MymchT (Cosmic Indigo Purple to Oceanic Cyan Blue)
object MymchtColors {
    val DeepSpaceBg = Color(0xFF0F0B1E) // Dark velvety base
    val StarryCloudStart = Color(0xFF1E112C)
    val StarryCloudEnd = Color(0xFF0C132E)
    
    val PrimaryIndigo = Color(0xFF8A2387)
    val PrimaryPink = Color(0xFFE94057)
    val AccentOrange = Color(0xFFF27121)
    val AccentCyan = Color(0xFF00B4DB)
    val AccentBlue = Color(0xFF0083B0)

    val GlassBgLight = Color(0x1FFFFFFF) // Translucent glass fill
    val GlassBorderLight = Color(0x33FFFFFF) // Thin white glowing edge
    
    val CardTintFill = Color(0x2E1E113C) // Dark glass tint
    val CardBorderTint = Color(0x398A2387) // Purple outer glaze

    // Premium Linear Brushes
    val SpaceGradient = Brush.verticalGradient(
        colors = listOf(StarryCloudStart, DeepSpaceBg, StarryCloudEnd)
    )
    
    val WarmGlowGradient = Brush.linearGradient(
        colors = listOf(PrimaryIndigo, PrimaryPink, AccentOrange)
    )
    
    val CoolGlowGradient = Brush.linearGradient(
        colors = listOf(AccentCyan, AccentBlue, PrimaryIndigo)
    )
    
    val AccentGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8A2387), Color(0xFFE94057))
    )
}

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MymchtColors.SpaceGradient),
        content = content
    )
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    tintColor: Color = MymchtColors.GlassBgLight,
    borderColor: Color = MymchtColors.GlassBorderLight,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(tintColor)
            .border(borderWidth, borderColor, RoundedCornerShape(cornerRadius))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            content = content
        )
    }
}

@Composable
fun NeonGlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.5.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassmorphicCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        borderWidth = borderWidth,
        tintColor = MymchtColors.CardTintFill,
        borderColor = MymchtColors.CardBorderTint,
        content = content
    )
}

@Composable
fun GlassmorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0x3EFFFFFF),
            contentColor = Color.White,
            disabledContainerColor = Color(0x13FFFFFF),
            disabledContentColor = Color(0x44FFFFFF)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        content = content
    )
}
