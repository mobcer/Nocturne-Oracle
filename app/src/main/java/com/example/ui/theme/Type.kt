package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage

// Artistic English font families (bundled locally in res/font/)
val CinzelDecorativeFamily = FontFamily(
    Font(R.font.cinzel_decorative, FontWeight.Normal),
    Font(R.font.cinzel_decorative, FontWeight.Bold)
)

val CormorantGaramondFamily = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold)
)

// Expressive Farsi font families (bundled locally in res/font/)
val LalezarFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal)
)

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold)
)

fun typographyFor(language: AppLanguage): Typography {
    return when (language) {
        AppLanguage.EN -> Typography(
            displayLarge = TextStyle(
                fontFamily = CinzelDecorativeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 44.sp,
                letterSpacing = 2.sp
            ),
            displayMedium = TextStyle(
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = 42.sp,
                letterSpacing = 0.6.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = CinzelDecorativeFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = 3.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = CinzelDecorativeFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                letterSpacing = 2.5.sp
            ),
            titleLarge = TextStyle(
                fontFamily = CinzelDecorativeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                letterSpacing = 3.sp
            ),
            titleMedium = TextStyle(
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.8.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp
            ),
            labelLarge = TextStyle(
                fontFamily = CinzelDecorativeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 2.2.sp
            ),
            labelMedium = TextStyle(
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 1.sp
            )
        )

        AppLanguage.FA -> Typography(
            displayLarge = TextStyle(
                fontFamily = LalezarFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 38.sp,
                lineHeight = 50.sp,
                letterSpacing = 0.sp
            ),
            displayMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                lineHeight = 46.sp,
                letterSpacing = 0.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = LalezarFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 28.sp,
                lineHeight = 38.sp,
                letterSpacing = 0.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = LalezarFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 34.sp,
                letterSpacing = 0.sp
            ),
            titleLarge = TextStyle(
                fontFamily = LalezarFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 22.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.sp
            ),
            titleMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp
            ),
            labelLarge = TextStyle(
                fontFamily = LalezarFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.sp
            ),
            labelMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            )
        )
    }
}
