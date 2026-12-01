package com.caro.racing.data

import com.caro.racing.data.model.Level
import com.caro.racing.data.model.LevelType
import com.caro.racing.data.model.MapInfo

/** 100 levels: 25 per map. Every 5th level is a Boss race, every 5th+3 is a Time Trial. */
object LevelCatalog {
    const val LEVELS_PER_MAP = 25
    const val TOTAL = 100

    val maps: List<MapInfo> = MapThemes.all.map {
        MapInfo(it.id, it.name, it.id * LEVELS_PER_MAP + 1, (it.id + 1) * LEVELS_PER_MAP)
    }

    val levels: List<Level> = (1..TOTAL).map { make(it) }

    fun level(id: Int): Level = levels[(id - 1).coerceIn(0, TOTAL - 1)]

    fun levelsOf(mapId: Int): List<Level> = levels.filter { it.mapId == mapId }

    private fun make(id: Int): Level {
        val mapId = (id - 1) / LEVELS_PER_MAP
        val idx = (id - 1) % LEVELS_PER_MAP
        val type = when {
            id % 5 == 0 -> LevelType.BOSS
            id % 5 == 3 -> LevelType.TIME_TRIAL
            else -> LevelType.RACE
        }
        val d = id / 100f
        val laps = 2 + idx / 9
        val ai = when (type) {
            LevelType.TIME_TRIAL -> 0
            LevelType.BOSS -> maxOf(5, minOf(7, 3 + idx / 6))
            LevelType.RACE -> minOf(7, 3 + idx / 6)
        }
        val diff = (0.04f + 0.96f * d + if (type == LevelType.BOSS) 0.05f else 0f).coerceAtMost(1.05f)
        val segments = 1200 + idx * 25
        val totalDist = segments * 200f * laps
        val target = totalDist / (8000f + 3000f * d)
        return Level(id, mapId, idx, type, laps, ai, diff, segments, target, seed = id * 1009 + 17)
    }
}
