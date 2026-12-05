/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Compatibility helpers mapping Material3 1.2+/Expressive tonal surface roles
 * and motion specs onto Material3 1.1.0 for Android 13 while preserving visual parity.
 */
val ColorScheme.surfaceContainer: Color
    get() = surfaceColorAtElevation(3.dp)

val ColorScheme.surfaceContainerHighest: Color
    get() = surfaceColorAtElevation(12.dp)

val ColorScheme.surfaceBright: Color
    get() = if (surface.luminance() >= 0.5f) surface else surfaceColorAtElevation(6.dp)

object DolbyMotion {
    fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f)

    fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 1600f)

    fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 800f)
}
