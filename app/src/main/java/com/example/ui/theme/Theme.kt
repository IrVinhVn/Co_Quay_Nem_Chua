package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NemColorScheme = lightColorScheme(
    primary = NemButtonGreen,
    onPrimary = NemTextWhite,
    primaryContainer = NemLightGreen,
    onPrimaryContainer = NemOutlineInk,
    secondary = NemFlowerPurple,
    onSecondary = NemTextWhite,
    secondaryContainer = NemGarlicWhite,
    onSecondaryContainer = NemOutlineInk,
    tertiary = NemPink,
    onTertiary = NemOutlineInk,
    error = NemChiliRed,
    onError = NemTextWhite,
    background = NemBackground,
    onBackground = NemOutlineInk,
    surface = NemCardWhite,
    onSurface = NemOutlineInk,
    surfaceVariant = NemLightGreen,
    onSurfaceVariant = NemOutlineInk,
    outline = NemOutlineInk,
    outlineVariant = NemPlateShadow,
)

// Vuông góc hoàn toàn theo phong cách pixel art
private val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

@Composable
fun CoQuayNemChuaTheme(content: @Composable () -> Unit) {
    // Luôn dùng bảng màu cố định, không dùng dynamic color, không đổi theo chế độ tối
    MaterialTheme(
        colorScheme = NemColorScheme,
        typography = NemTypography,
        shapes = PixelShapes,
        content = content,
    )
}
