package chess.openings.ui.eco

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import chess.openings.data.EcoVolume

/** The five line colours, taken from ECOkaiju's seek_bar_progress1..5 / seek_bar_thumb1..5. */
val EcoVolume.color: Color
    get() = when (this) {
        EcoVolume.A -> Color(0xFFC90105)
        EcoVolume.B -> Color(0xFFFFDD00)
        EcoVolume.C -> Color(0xFFACDB6C)
        EcoVolume.D -> Color(0xFF009AD1)
        EcoVolume.E -> Color(0xFF9841B8)
    }

/** Black on the light colours (B, C), white on the dark ones (A, D, E). */
val Color.onEcoColor: Color
    get() = if (luminance() > 0.55f) Color(0xFF1A1C16) else Color.White

/** Keeps the code readable on the app's light surface: B's yellow gets darkened. */
val Color.readableOnSurface: Color
    get() = if (luminance() > 0.55f) Color(0xFF6B5300) else this

@Composable
fun ecoSliderColors(color: Color): SliderColors = SliderDefaults.colors(
    thumbColor = color,
    activeTrackColor = color,
    inactiveTrackColor = color.copy(alpha = 0.22f),
    activeTickColor = Color.Transparent,
    inactiveTickColor = Color.Transparent,
)