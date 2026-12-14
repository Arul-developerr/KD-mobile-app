package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val ManropeFontFamily = FontFamily(
    Font(R.font.manrope_400, FontWeight.Normal),
    Font(R.font.manrope_500, FontWeight.Medium),
    Font(R.font.manrope_600, FontWeight.SemiBold),
    Font(R.font.manrope_700, FontWeight.Bold),
    Font(R.font.manrope_800, FontWeight.ExtraBold)
)

val NotoSansTamilFontFamily = FontFamily(
    Font(R.font.noto_sans_tamil_400, FontWeight.Normal),
    Font(R.font.noto_sans_tamil_500, FontWeight.Medium),
    Font(R.font.noto_sans_tamil_600, FontWeight.SemiBold),
    Font(R.font.noto_sans_tamil_700, FontWeight.Bold),
    Font(R.font.noto_sans_tamil_800, FontWeight.ExtraBold)
)

fun buildThulirTypography(language: String): Typography {
    val activeFamily = if (language == "ta") NotoSansTamilFontFamily else ManropeFontFamily
    return Typography(
        // Weather temperature & hero metrics: 48sp ExtraBold
        displayLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 48.sp,
            lineHeight = 52.sp,
            letterSpacing = (-1.0).sp
        ),
        // Page headings: 28–32sp ExtraBold
        displaySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.5).sp
        ),
        // Financial & key metric values: 26sp ExtraBold
        headlineMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.4).sp
        ),
        // Greeting & Section headings: 22–24sp ExtraBold
        headlineSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.25).sp
        ),
        // Card titles: 19–20sp Bold
        titleLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 25.sp,
            letterSpacing = (-0.15).sp
        ),
        titleMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 23.sp
        ),
        titleSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        // Body text: 16sp Medium (never thin)
        bodyLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 23.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        bodySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        // Supporting labels: 14–15sp SemiBold / Bold
        labelLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp
        ),
        labelSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 15.sp
        )
    )
}
