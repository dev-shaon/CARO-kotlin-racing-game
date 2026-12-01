package com.caro.racing.domain

import com.caro.racing.data.model.Level
import com.caro.racing.data.model.LevelType

object RewardCalculator {
    /** Race: 1st=3 stars, 2nd=2, 3rd=1, otherwise lose. Time trial: judged against target time. */
    fun starsFor(level: Level, rank: Int, time: Float): Int =
        if (level.type == LevelType.TIME_TRIAL) {
            when {
                time <= level.targetTimeSec -> 3
                time <= level.targetTimeSec * 1.10f -> 2
                time <= level.targetTimeSec * 1.25f -> 1
                else -> 0
            }
        } else when (rank) {
            1 -> 3
            2 -> 2
            3 -> 1
            else -> 0
        }

    /** Diamonds for a first-time clear, before bonuses. Scales with level number. */
    fun reward(level: Level, stars: Int): Int {
        val base = 40 + level.id * 3
        val byStars = when (stars) {
            3 -> 1.0f
            2 -> 0.7f
            1 -> 0.45f
            else -> 0f
        }
        val boss = if (level.type == LevelType.BOSS) 2 else 1
        return (base * byStars).toInt() * boss
    }
}
