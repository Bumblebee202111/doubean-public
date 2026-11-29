package com.github.bumblebee202111.doubean.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

private val BaseTextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

private val DisplayLarge = BaseTextStyle.copy(
    fontSize = 40.sp,
    lineHeight = 48.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val DisplayMedium = BaseTextStyle.copy(
    fontSize = 34.sp,
    lineHeight = 42.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val DisplaySmall = BaseTextStyle.copy(
    fontSize = 30.sp,
    lineHeight = 38.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val HeadlineLarge = BaseTextStyle.copy(
    fontSize = 26.sp,
    lineHeight = 34.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val HeadlineMedium = BaseTextStyle.copy(
    fontSize = 24.sp,
    lineHeight = 32.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val HeadlineSmall = BaseTextStyle.copy(
    fontSize = 22.sp,
    lineHeight = 30.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val TitleLarge = BaseTextStyle.copy(
    fontSize = 20.sp,
    lineHeight = 26.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val TitleMedium = BaseTextStyle.copy(
    fontSize = 16.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val TitleSmall = BaseTextStyle.copy(
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
private val BodyLarge = BaseTextStyle.copy(
    fontSize = 16.sp,
    lineHeight = 24.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = 0.sp,
)
private val BodyMedium = BaseTextStyle.copy(
    fontSize = 14.sp,
    lineHeight = 21.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = 0.sp,
)
private val BodySmall = BaseTextStyle.copy(
    fontSize = 12.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = 0.sp,
)
private val LabelLarge = BaseTextStyle.copy(
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.1.sp,
)
private val LabelMedium = BaseTextStyle.copy(
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.2.sp,
)
private val LabelSmall = BaseTextStyle.copy(
    fontSize = 11.sp,
    lineHeight = 15.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.2.sp,
)

private fun TextStyle.emphasized(): TextStyle = copy(
    fontWeight = when (fontWeight) {
        FontWeight.Normal -> FontWeight.Medium
        FontWeight.Medium -> FontWeight.SemiBold
        else -> FontWeight.Bold
    }
)

val AppTypography = Typography(
    displayLarge = DisplayLarge,
    displayMedium = DisplayMedium,
    displaySmall = DisplaySmall,
    headlineLarge = HeadlineLarge,
    headlineMedium = HeadlineMedium,
    headlineSmall = HeadlineSmall,
    titleLarge = TitleLarge,
    titleMedium = TitleMedium,
    titleSmall = TitleSmall,
    bodyLarge = BodyLarge,
    bodyMedium = BodyMedium,
    bodySmall = BodySmall,
    labelLarge = LabelLarge,
    labelMedium = LabelMedium,
    labelSmall = LabelSmall,
    displayLargeEmphasized = DisplayLarge.emphasized(),
    displayMediumEmphasized = DisplayMedium.emphasized(),
    displaySmallEmphasized = DisplaySmall.emphasized(),
    headlineLargeEmphasized = HeadlineLarge.emphasized(),
    headlineMediumEmphasized = HeadlineMedium.emphasized(),
    headlineSmallEmphasized = HeadlineSmall.emphasized(),
    titleLargeEmphasized = TitleLarge.emphasized(),
    titleMediumEmphasized = TitleMedium.emphasized(),
    titleSmallEmphasized = TitleSmall.emphasized(),
    bodyLargeEmphasized = BodyLarge.emphasized(),
    bodyMediumEmphasized = BodyMedium.emphasized(),
    bodySmallEmphasized = BodySmall.emphasized(),
    labelLargeEmphasized = LabelLarge.emphasized(),
    labelMediumEmphasized = LabelMedium.emphasized(),
    labelSmallEmphasized = LabelSmall.emphasized(),
)