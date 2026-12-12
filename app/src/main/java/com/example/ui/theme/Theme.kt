package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemeMode(
    val titleEn: String,
    val titleHi: String,
    val titleRu: String,
    val primaryColor: Color,
    val isDark: Boolean
) {
    DUDI_RED("Dudi Classic Red", "दूदी क्लासिक लाल", "Dudi Классический Красный", DudiRedPrimary, false),
    DARK_RED("Midnight Crimson", "मिडनाइट क्रिमसन", "Полночный Багровый", Color(0xFFEF4444), true),
    ROYAL_BLUE("Royal Sapphire", "रॉयल नीलम", "Королевский Сапфир", Color(0xFF2563EB), false),
    EMERALD_GREEN("Forest Emerald", "वन पन्ना", "Лесной Изумруд", Color(0xFF059669), false),
    DEEP_AMOLED("Pure AMOLED Dark", "प्योर AMOLED डार्क", "Чистый AMOLED Темный", Color(0xFFE5322D), true)
}

private val DarkColorScheme =
  darkColorScheme(
      primary = DudiRedPrimary,
      secondary = PurpleGrey80,
      tertiary = Pink80,
      background = Color(0xFF0F172A),
      surface = Color(0xFF1E293B)
  )

private val LightColorScheme =
  lightColorScheme(
      primary = DudiRedPrimary,
      secondary = Color(0xFFB91C1C),
      tertiary = Color(0xFFF59E0B),
      background = Color(0xFFF8FAFC),
      surface = Color.White
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
