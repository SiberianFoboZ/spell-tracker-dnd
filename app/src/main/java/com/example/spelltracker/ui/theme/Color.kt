package com.example.spelltracker.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Палитра приложения в стиле «магический фиолетовый + золото».
 *
 * Тёмный фон, фиолетовые акценты, золото для важных значений (текущий
 * caster level, кнопки действий). Кремовый и серые — для иерархии текста.
 */
object AppColors {
    // Фоны
    val BgDark        = Color(0xFF130F20)
    val BgMid         = Color(0xFF5A2A8A)
    val BgPurpleDeep  = Color(0xFF241935)
    val PurpleDeep    = BgPurpleDeep  // алиас для использования вне background
    val CardBg        = Color(0xFF251E37)
    val CardBgLighter = Color(0xFF352648)

    // Акценты
    val Purple        = Color(0xFF7B2FB4)
    val PurpleLight   = Color(0xFFCCAAFF)
    val Gold          = Color(0xFFFFD16F)
    val GoldDeep      = Color(0xFFB8901A)
    val Cream         = Color(0xFFF4E4C1)

    // Текст
    val TextWhite     = Color(0xFFF8F3FF)
    val TextGrey      = Color(0xFFC4B9D6)
    val TextGreyDark  = Color(0xFFA094B6)

    // Состояния
    val Error         = Color(0xFFFF8A9B)
    val Outline       = Color(0xFF524368)

    // Ячейки заклинаний: потраченные блоки (Этап 15)
    val SlotUsed      = Color(0xFF453854)   // фон серого блока (тёмно-фиолетовый)
    val SlotUsedEdge  = Color(0xFF62516F)   // рамка серого блока

    val Mint = Color(0xFF7DE1BE)
    val Sky = Color(0xFF83D4FF)
    val ScreenGradient: Brush = Brush.verticalGradient(listOf(BgPurpleDeep, BgDark))
    val Banner = Brush.horizontalGradient(listOf(Color(0xFF493066), Color(0xFF302344)))
}
