package com.studyflow.planner.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studyflow.planner.data.Priority

val Navy = Color(0xFF0B1020)
val NavySurface = Color(0xFF141A2E)
val NavyCard = Color(0xFF1B2340)
val SoftLilac = Color(0xFFC9BEFF)
val Purple = Color(0xFF8B7CFF)
val DeepPurple = Color(0xFF3A2C78)
val SoftBlue = Color(0xFF8EC5FF)
val DeepBlue = Color(0xFF1C4E86)
val TextPrimary = Color(0xFFF3F5FF)
val TextMuted = Color(0xFFB7BED6)
val OutlineColor = Color(0xFF3A4468)
val HighPriority = Color(0xFFFF8FA3)
val MediumPriority = Color(0xFFFFC56E)
val LowPriority = Color(0xFF7EE0C6)

private val StudyColors = darkColorScheme(
    primary = SoftLilac,
    onPrimary = Color(0xFF2A1864),
    primaryContainer = DeepPurple,
    onPrimaryContainer = Color(0xFFE8E2FF),
    secondary = SoftBlue,
    onSecondary = Color(0xFF042844),
    secondaryContainer = DeepBlue,
    onSecondaryContainer = Color(0xFFD6EBFF),
    tertiary = LowPriority,
    onTertiary = Color(0xFF04342A),
    background = Navy,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextMuted,
    outline = OutlineColor,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val StudyTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp)
)

private val StudyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun priorityColor(priority: Priority): Color = when (priority) {
    Priority.HIGH -> HighPriority
    Priority.MEDIUM -> MediumPriority
    Priority.LOW -> LowPriority
}

@Composable
fun StudyFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyColors,
        typography = StudyTypography,
        shapes = StudyShapes,
        content = content
    )
}
