package com.caro.racing.data

import com.caro.racing.data.model.Car
import com.caro.racing.data.model.CarStats
import com.caro.racing.data.model.Tier
import kotlin.random.Random

/** 100 cars generated deterministically: 1 starter, 39 common, 30 rare, 20 epic, 10 legendary. */
object CarCatalog {
    private val adjectives = listOf("Swift", "Blaze", "Storm", "Viper", "Nova", "Raven", "Titan", "Phantom", "Cobra", "Apex")
    private val nouns = listOf("GT", "RS", "X", "Turbo", "Zero", "Vortex", "Drift", "Rocket", "Fury", "Prime")
    private val palette = longArrayOf(
        0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFDD835, 0xFF8E24AA, 0xFFFB8C00,
        0xFF00ACC1, 0xFFEC407A, 0xFF6D4C41, 0xFF546E7A, 0xFFECEFF1, 0xFF263238
    )

    

    val cars: List<Car> = (0 until 100).map { build(it) }

    fun byId(id: Int): Car = cars[id.coerceIn(0, cars.size - 1)]

    private fun tierOf(id: Int) = when {
        id == 0 -> Tier.STARTER
        id < 40 -> Tier.COMMON
        id < 70 -> Tier.RARE
        id < 90 -> Tier.EPIC
        else -> Tier.LEGENDARY
    }

    private fun lerp(a: Int, b: Int, t: Float) = ((a + (b - a) * t).toInt() / 10) * 10

    private fun build(id: Int): Car {
        val tier = tierOf(id)
        val rnd = Random(id * 7919 + 13)
        val base = 18 + id * 0.7
        fun stat(jitter: Int) = (base + rnd.nextInt(-jitter, jitter + 1)).toInt().coerceIn(10, 100)
        val stats = CarStats(stat(6), stat(8), stat(8), stat(8), stat(10))
        val price = when (tier) {
            Tier.STARTER -> 0
            Tier.COMMON -> lerp(80, 600, (id - 1) / 38f)
            Tier.RARE -> lerp(800, 2000, (id - 40) / 29f)
            Tier.EPIC -> lerp(2500, 5000, (id - 70) / 19f)
            Tier.LEGENDARY -> lerp(6000, 10000, (id - 90) / 9f)
        }
        return Car(
            id = id,
            name = "${adjectives[id / 10]} ${nouns[id % 10]}",
            tier = tier,
            price = price,
            stats = stats,
            bodyColor = palette[(id * 5 + id / 12) % palette.size],
            shape = id % 5
        )
    }
}
