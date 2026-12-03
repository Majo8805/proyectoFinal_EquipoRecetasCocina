package equipo.recetario.saborio.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

private val ColorScheme.isSaborioDark: Boolean
    get() = background == DarkBackground

val ColorScheme.recipeSection: Color
    get() = if (isSaborioDark) DarkSurface else LightBrownGrey

val ColorScheme.recipeSubsection: Color
    get() = if (isSaborioDark) DarkSurfaceVariant else Color.White

val ColorScheme.recipeInputWell: Color
    get() = if (isSaborioDark) DarkSurfaceVariant else Color(0xFFF7F3ED)

val ColorScheme.recipeInput: Color
    get() = if (isSaborioDark) DarkBackground else Color.White

val ColorScheme.recipePhotoGradientStart: Color
    get() = if (isSaborioDark) DarkSurface else BackgrounLightBrown

val ColorScheme.recipePhotoGradientEnd: Color
    get() = if (isSaborioDark) DarkSurfaceVariant else Color(0xFFEADBCE)
