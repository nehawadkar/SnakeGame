package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Primary Meadow & Jungle Palette
val MeadowGreenBright = Color(0xFF56D62D)
val MeadowGreenMid = Color(0xFF39B520)
val MeadowGreenDark = Color(0xFF1A7A16)
val ForestDeep = Color(0xFF0E3F19)
val ForestMid = Color(0xFF1A5E25)
val SkyMeadowTop = Color(0xFF5BD3FF)
val SkyMeadowGlow = Color(0xFFBDF5A8)

// Board Grass & Cobblestone Colors
val GrassLightCell = Color(0xFF7ED93A)
val GrassDarkCell = Color(0xFF69C72C)
val GrassShadowTint = Color(0x33164B0C)
val StoneFillLight = Color(0xFFD9C3A3)
val StoneFillMid = Color(0xFFC2A681)
val StoneFillDark = Color(0xFF937754)
val StoneOutline = Color(0xFF5D462B)

// Wooden Sign Colors
val WoodHighlight = Color(0xFFE09142)
val WoodMid = Color(0xFFBC6A22)
val WoodDark = Color(0xFF814011)
val WoodBorder = Color(0xFF4F2407)

// Cream Parchment Card Colors
val ParchmentFill = Color(0xFFFFF6E3)
val ParchmentEdge = Color(0xFFE2C391)
val WarmInk = Color(0xFF42220B)
val WarmInkSecondary = Color(0xFF6F4727)

// Glossy Button Gradients
val PlayGreenTop = Color(0xFF6CF238)
val PlayGreenBottom = Color(0xFF1A9E14)
val PlayGreenRim = Color(0xFF10680D)

val RoyalPurpleTop = Color(0xFFA76BFF)
val RoyalPurpleBottom = Color(0xFF6226D9)
val RoyalPurpleRim = Color(0xFF3E1299)

val SkyBlueTop = Color(0xFF47C5FF)
val SkyBlueBottom = Color(0xFF1476E0)
val SkyBlueRim = Color(0xFF0A4999)

val SunnyAmberTop = Color(0xFFFFCA3A)
val SunnyAmberBottom = Color(0xFFE8790C)
val SunnyAmberRim = Color(0xFFA84900)

val CoralRedTop = Color(0xFFFF5C54)
val CoralRedBottom = Color(0xFFD61F1F)
val CoralRedRim = Color(0xFF8E0F0F)

// Snake & Fruit 3D Palette
val SnakeHeadHighlight = Color(0xFFA6FF57)
val SnakeBodyLight = Color(0xFF64E332)
val SnakeBodyMid = Color(0xFF38B822)
val SnakeBodyShadow = Color(0xFF1C7514)
val SnakeBellyYellow = Color(0xFFF6E84E)
val SnakeTongueRed = Color(0xFFFF3647)
val SnakeEyeDark = Color(0xFF16221A)

val AppleRedBright = Color(0xFFFF4646)
val AppleRedDark = Color(0xFFB51019)
val StrawberryBright = Color(0xFFFF2E55)
val StrawberryDark = Color(0xFFA80E2E)
val OrangeFruitBright = Color(0xFFFFA924)
val OrangeFruitDark = Color(0xFFCF5E00)
val BananaYellowBright = Color(0xFFFFEA47)
val BananaYellowDark = Color(0xFFD99A00)

val StarGoldBright = Color(0xFFFFE53B)
val StarGoldMid = Color(0xFFFFAE00)
val StarGoldBorder = Color(0xFFB86500)
val HudPillBackground = Color(0xCC162919)

@Immutable
data class ButtonPalette(
    val top: Color,
    val bottom: Color,
    val rim: Color,
    val content: Color = Color.White
)

@Immutable
data class CartoonColors(
    val grassLight: Color = GrassLightCell,
    val grassDark: Color = GrassDarkCell,
    val grassShadow: Color = GrassShadowTint,
    val stoneLight: Color = StoneFillLight,
    val stoneMid: Color = StoneFillMid,
    val stoneDark: Color = StoneFillDark,
    val stoneOutline: Color = StoneOutline,
    val woodHighlight: Color = WoodHighlight,
    val woodMid: Color = WoodMid,
    val woodDark: Color = WoodDark,
    val woodBorder: Color = WoodBorder,
    val parchmentFill: Color = ParchmentFill,
    val parchmentEdge: Color = ParchmentEdge,
    val warmInk: Color = WarmInk,
    val warmInkSecondary: Color = WarmInkSecondary,
    val hudPill: Color = HudPillBackground,
    val starBright: Color = StarGoldBright,
    val starMid: Color = StarGoldMid,
    val starBorder: Color = StarGoldBorder,
    val playButton: ButtonPalette = ButtonPalette(PlayGreenTop, PlayGreenBottom, PlayGreenRim),
    val purpleButton: ButtonPalette = ButtonPalette(RoyalPurpleTop, RoyalPurpleBottom, RoyalPurpleRim),
    val blueButton: ButtonPalette = ButtonPalette(SkyBlueTop, SkyBlueBottom, SkyBlueRim),
    val amberButton: ButtonPalette = ButtonPalette(SunnyAmberTop, SunnyAmberBottom, SunnyAmberRim),
    val redButton: ButtonPalette = ButtonPalette(CoralRedTop, CoralRedBottom, CoralRedRim),
    val lockedButton: ButtonPalette = ButtonPalette(Color(0xFF7A8794), Color(0xFF4D5863), Color(0xFF333B42))
)
