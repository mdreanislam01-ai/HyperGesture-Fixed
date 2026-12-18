// Copyright (C) 2026  Henrique Almeida <me@h3nc4.com>
//
// This file is part of HyperGesture.
//
// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <https://www.gnu.org/licenses/>.

package com.rean.gesture.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// HyperGesture Fixed brand palette: teal gesture accent and deep-navy contrast.
// Every role is set explicitly: overriding only a few leaves the rest on Material 3's
// purple baseline, which made the tonal button lavender and the card surfaces pink-grey.

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2F7CF6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E3FA),
    onPrimaryContainer = Color(0xFF0B2A57),
    secondary = Color(0xFF16202E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7E3FA),
    onSecondaryContainer = Color(0xFF16305C),
    tertiary = Color(0xFF22B8A7),
    onTertiary = Color.White,
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF10151C),
    surface = Color.White,
    onSurface = Color(0xFF10151C),
    surfaceVariant = Color(0xFFE3E8F0),
    onSurfaceVariant = Color(0xFF48525F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F5FA),
    surfaceContainer = Color(0xFFECF0F7),
    surfaceContainerHigh = Color(0xFFE6EBF3),
    surfaceContainerHighest = Color(0xFFE0E6EF),
    outline = Color(0xFF79808B),
    outlineVariant = Color(0xFFC9D0DA),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF22B8A7),
    onPrimary = Color(0xFF102C43),
    primaryContainer = Color(0xFF145A64),
    onPrimaryContainer = Color(0xFFB8F3E9),
    secondary = Color(0xFFB7CCD8),
    onSecondary = Color(0xFF23303F),
    secondaryContainer = Color(0xFF2A3F5C),
    onSecondaryContainer = Color(0xFFD7E3FA),
    tertiary = Color(0xFF22B8A7),
    onTertiary = Color(0xFF0B2A57),
    background = Color(0xFF10151C),
    onBackground = Color(0xFFE6EAF0),
    surface = Color(0xFF151B23),
    onSurface = Color(0xFFE6EAF0),
    surfaceVariant = Color(0xFF2A3644),
    onSurfaceVariant = Color(0xFFC0C8D4),
    surfaceContainerLowest = Color(0xFF0B0F14),
    surfaceContainerLow = Color(0xFF151B23),
    surfaceContainer = Color(0xFF1A222C),
    surfaceContainerHigh = Color(0xFF232C38),
    surfaceContainerHighest = Color(0xFF2C3644),
    outline = Color(0xFF8A93A0),
    outlineVariant = Color(0xFF3C4654),
)

private val LocalDarkTheme = staticCompositionLocalOf { false }

val successContainer: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFF173D2A) else Color(0xFFD3F3DF)

val onSuccessContainer: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFFA8E5BF) else Color(0xFF06331A)

/** Strong enough for a status dot on the plain surface, in either theme. */
val success: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFF6DD596) else Color(0xFF217A48)

val warning: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFFFFB951) else Color(0xFFB56300)

val warningContainer: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFF4C3300) else Color(0xFFFFE6B8)

val onWarningContainer: Color
    @Composable @ReadOnlyComposable get() = if (LocalDarkTheme.current) Color(0xFFFFDFA0) else Color(0xFF3A2600)

// Wallpaper-derived dynamic colour is deliberately not used: it makes the palette
// unpredictable - on a neutral wallpaper everything renders grey and the badges turn muddy.
@Composable
fun HyperGestureTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = Typography(
                headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
                titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 26.sp),
                titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
                bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
                bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
                labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.5.sp),
            ),
            shapes = Shapes(
                extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            ),
            content = content,
        )
    }
}
