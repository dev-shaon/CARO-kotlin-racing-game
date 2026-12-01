package com.caro.racing.data

import com.caro.racing.data.model.Decor
import com.caro.racing.data.model.MapTheme

object MapThemes {
    val all: List<MapTheme> = listOf(
        MapTheme(
            0, "Jungle", "Muddy tracks under a green canopy",
            0xFF6FCFB8, 0xFFD8F5D0, 0xFF2E7D4F,
            0xFF2E8B3A, 0xFF277D33, 0xFF5A5A5E, 0xFF535357,
            0xFFFFFFFF, 0xFFD32F2F, 0xFFF5F5F5,
            Decor.JUNGLE_TREE, Decor.BUSH, false, 0.92f
        ),
        MapTheme(
            1, "Mountain", "Sharp bends high above the clouds",
            0xFF5B86E5, 0xFFB8D4F0, 0xFF6D6D7A,
            0xFF6B8E4E, 0xFF617F46, 0xFF4A4A50, 0xFF444449,
            0xFFFFFFFF, 0xFFD32F2F, 0xFFF5F5F5,
            Decor.PINE, Decor.ROCK, false, 1.0f
        ),
        MapTheme(
            2, "Snow Road", "Icy asphalt, low grip, heavy flurries",
            0xFF9FB6CD, 0xFFEAF2F8, 0xFFB7C7D9,
            0xFFF4F8FB, 0xFFE3EBF2, 0xFF7C8793, 0xFF76818D,
            0xFFFFFFFF, 0xFF29B6F6, 0xFFFFFFFF,
            Decor.SNOW_PINE, Decor.ROCK, true, 0.78f
        ),
        MapTheme(
            3, "Desert", "Endless dunes and scorching straights",
            0xFFFFA64D, 0xFFFFE7B3, 0xFFD08A4A,
            0xFFEBC27A, 0xFFE2B76C, 0xFF55504A, 0xFF4D4842,
            0xFFFFFFFF, 0xFFE65100, 0xFFFFF59D,
            Decor.CACTUS, Decor.ROCK, false, 0.95f
        )
    )

    fun byId(id: Int): MapTheme = all[id.coerceIn(0, all.size - 1)]
}
