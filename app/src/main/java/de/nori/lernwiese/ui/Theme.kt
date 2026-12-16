package de.nori.lernwiese.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.R
import de.nori.lernwiese.model.AreaId

object NoriColors {
    val Cream = Color(0xFFFFF8EA)
    val CreamDark = Color(0xFFF1E4CE)
    val Paper = Color(0xFFFFFDF7)
    val Ink = Color(0xFF24343D)
    val InkSoft = Color(0xFF56656C)
    val InkFaint = Color(0xFF879397)
    val Yellow = Color(0xFFF6C945)
    val YellowSoft = Color(0xFFFFE9A6)
    val Moss = Color(0xFF4F7D44)
    val MossSoft = Color(0xFFE2F0D8)
    val Sky = Color(0xFF78B8C9)
    val SkySoft = Color(0xFFE0F1F4)
    val Coral = Color(0xFFB95845)
    val CoralSoft = Color(0xFFFCE3D9)
    val Lavender = Color(0xFF7468AD)
    val LavenderSoft = Color(0xFFECE7F9)
    val Success = Color(0xFF397647)
    val SuccessSoft = Color(0xFFE6F2DF)
    val Shadow = Color(0x2224343D)
}

val NunitoFamily = FontFamily(
    Font(R.font.nunito_400, FontWeight.Normal),
    Font(R.font.nunito_600, FontWeight.SemiBold),
    Font(R.font.nunito_700, FontWeight.Bold)
)

val FredokaFamily = FontFamily(
    Font(R.font.fredoka_500, FontWeight.Medium),
    Font(R.font.fredoka_600, FontWeight.SemiBold),
    Font(R.font.fredoka_700, FontWeight.Bold)
)

private val NoriTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        lineHeight = 56.sp,
        color = NoriColors.Ink
    ),
    displayMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        color = NoriColors.Ink
    ),
    headlineLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        color = NoriColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = NoriColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = NoriColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = NunitoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = NoriColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = NunitoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        color = NoriColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = NunitoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        color = NoriColors.InkSoft
    ),
    labelLarge = TextStyle(
        fontFamily = NunitoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        color = NoriColors.Ink
    ),
    labelMedium = TextStyle(
        fontFamily = NunitoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = NoriColors.InkSoft
    )
)

private val NoriColorScheme = lightColorScheme(
    primary = NoriColors.Yellow,
    onPrimary = NoriColors.Ink,
    secondary = NoriColors.Moss,
    onSecondary = NoriColors.Paper,
    tertiary = NoriColors.Coral,
    background = NoriColors.Cream,
    onBackground = NoriColors.Ink,
    surface = NoriColors.Paper,
    onSurface = NoriColors.Ink,
    surfaceVariant = NoriColors.CreamDark,
    onSurfaceVariant = NoriColors.InkSoft,
    outline = NoriColors.InkFaint
)

private val NoriShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(34.dp),
    extraLarge = RoundedCornerShape(44.dp)
)

@Composable
fun NoriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoriColorScheme,
        typography = NoriTypography,
        shapes = NoriShapes,
        content = content
    )
}

fun areaColor(area: AreaId): Color = when (area) {
    AreaId.NUMBERS -> NoriColors.Yellow
    AreaId.LETTERS -> NoriColors.Moss
    AreaId.WRITING -> NoriColors.Coral
    AreaId.THINKING -> NoriColors.Lavender
}

fun areaSoftColor(area: AreaId): Color = when (area) {
    AreaId.NUMBERS -> NoriColors.YellowSoft
    AreaId.LETTERS -> NoriColors.MossSoft
    AreaId.WRITING -> NoriColors.CoralSoft
    AreaId.THINKING -> NoriColors.LavenderSoft
}

fun areaOnColor(area: AreaId): Color = when (area) {
    AreaId.NUMBERS -> NoriColors.Ink
    AreaId.LETTERS -> NoriColors.Paper
    AreaId.WRITING -> NoriColors.Paper
    AreaId.THINKING -> NoriColors.Paper
}
