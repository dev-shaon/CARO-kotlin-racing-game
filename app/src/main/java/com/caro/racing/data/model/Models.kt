package com.caro.racing.data.model

enum class Tier(val label: String, val color: Long) {
    STARTER("Starter", 0xFF9E9E9E),
    COMMON("Common", 0xFF66BB6A),
    RARE("Rare", 0xFF42A5F5),
    EPIC("Epic", 0xFFAB47BC),
    LEGENDARY("Legendary", 0xFFFFB300)
}

data class CarStats(
    val topSpeed: Int = 0,
    val acceleration: Int = 0,
    val handling: Int = 0,
    val braking: Int = 0,
    val nitro: Int = 0
) {
    operator fun plus(o: CarStats) = CarStats(
        topSpeed + o.topSpeed, acceleration + o.acceleration,
        handling + o.handling, braking + o.braking, nitro + o.nitro
    )

    fun capped(max: Int = 150) = CarStats(
        topSpeed.coerceAtMost(max), acceleration.coerceAtMost(max),
        handling.coerceAtMost(max), braking.coerceAtMost(max), nitro.coerceAtMost(max)
    )
}

data class Car(
    val id: Int,
    val name: String,
    val tier: Tier,
    val price: Int,
    val stats: CarStats,
    val bodyColor: Long,
    val shape: Int
)

enum class PartCategory(val label: String) {
    ENGINE("Engine"), TIRES("Tires"), BRAKES("Brakes"), NITRO("Nitro"),
    SPOILER("Spoiler"), BODYKIT("Body kit"), PAINT("Paint"), RIMS("Rims")
}

data class Part(
    val id: Int,
    val category: PartCategory,
    val name: String,
    val price: Int,
    val bonus: CarStats = CarStats(),
    val color: Long = 0L,
    val variant: Int = 0,
    val surfaces: Set<Int> = emptySet()
)

/** A car with its equipped parts resolved into final stats + visuals. */
data class CarBuild(
    val car: Car,
    val stats: CarStats,
    val bodyColor: Long,
    val spoiler: Int,
    val kit: Int,
    val rimColor: Long,
    val surfaces: Set<Int>
)

enum class LevelType(val label: String) { RACE("Race"), TIME_TRIAL("Time trial"), BOSS("Boss") }

data class Level(
    val id: Int,
    val mapId: Int,
    val indexInMap: Int,
    val type: LevelType,
    val laps: Int,
    val aiCount: Int,
    val aiDifficulty: Float,
    val segments: Int,
    val targetTimeSec: Float,
    val seed: Int
)

data class MapInfo(val id: Int, val name: String, val firstLevel: Int, val lastLevel: Int)

enum class Decor { JUNGLE_TREE, BUSH, PINE, SNOW_PINE, CACTUS, ROCK }

data class MapTheme(
    val id: Int,
    val name: String,
    val tagline: String,
    val skyTop: Long,
    val skyBottom: Long,
    val mountain: Long,
    val grassA: Long,
    val grassB: Long,
    val roadA: Long,
    val roadB: Long,
    val rumbleA: Long,
    val rumbleB: Long,
    val lane: Long,
    val primary: Decor,
    val secondary: Decor,
    val snow: Boolean,
    val gripFactor: Float
)

data class PlayerProgress(
    val diamonds: Int = 150,
    val unlockedLevel: Int = 1,
    val stars: Map<Int, Int> = emptyMap(),
    val ownedCars: Set<Int> = setOf(0),
    val ownedParts: Set<Int> = emptySet(),
    val selectedCarId: Int = 0,
    /** carId -> (PartCategory.name -> partId) */
    val loadouts: Map<Int, Map<String, Int>> = emptyMap(),
    val lastDailyDay: Long = -1L
)

enum class PurchaseResult { SUCCESS, NOT_ENOUGH, ALREADY_OWNED, NOT_ALLOWED }

data class LevelReward(val diamonds: Int, val firstClear: Boolean, val mapCompleted: Boolean)
