package com.caro.racing.game

import com.caro.racing.data.model.CarBuild
import com.caro.racing.data.model.Level
import com.caro.racing.data.model.MapTheme
import kotlin.math.abs
import kotlin.random.Random

class AiCar(
    var z: Float,
    var x: Float,
    val maxSpeed: Float,
    val color: Long,
    val shape: Int
) {
    var speed = 0f
    var targetX = x
    var laneTimer = 1f
}

/**
 * Pure-Kotlin race simulation (no Android / Compose imports) so it can be unit-tested.
 * World: distance `z` along the track, lateral position `x` where -1..1 is the road.
 */
class RaceEngine(val level: Level, val build: CarBuild, val theme: MapTheme) {
    enum class Phase { COUNTDOWN, RUNNING, FINISHED }

    val track = Track.generate(level)
    val trackLength = track.count * Track.SEG_LEN
    val totalDistance = trackLength * level.laps

    // ---- car parameters derived from stats ----
    val maxSpeed = 8800f + build.stats.topSpeed * 40f
    private val accel = maxSpeed / (9f - build.stats.acceleration * 0.045f).coerceAtLeast(2.2f)
    private val brakeDecel = maxSpeed / (2.4f - build.stats.braking * 0.01f).coerceAtLeast(0.9f)
    private val gripFactor = if (theme.id in build.surfaces) 1f else theme.gripFactor
    private val steerRate = (1.5f + build.stats.handling * 0.025f) * gripFactor
    private val nitroDrain = 1f / (2.5f + build.stats.nitro * 0.05f)

    // ---- state ----
    var phase = Phase.COUNTDOWN; private set
    var countdown = 3.2f; private set
    var z = 0f; private set
    var x = 0f; private set
    var speed = 0f; private set
    var nitro = 1f; private set
    var nitroOn = false; private set
    var time = 0f; private set
    var shake = 0f; private set
    var bgScroll = 0f; private set
    var offRoad = false; private set
    var finishRank = 0; private set
    var finishTime = 0f; private set

    var steerInput = 0f
    var brakeInput = false
    var nitroInput = false

    private val rnd = Random(level.seed * 31 + 7)
    val ai = mutableListOf<AiCar>()

    init {
        val aiMax = 9500f + 3500f * level.aiDifficulty
        val lanes = floatArrayOf(-0.6f, 0.6f, 0f, -0.3f, 0.3f, -0.75f, 0.75f)
        for (i in 0 until level.aiCount) {
            ai += AiCar(
                z = 500f + i * 450f,
                x = lanes[i % lanes.size],
                maxSpeed = aiMax * (0.93f + rnd.nextFloat() * 0.07f),
                color = AI_COLORS[i % AI_COLORS.size],
                shape = rnd.nextInt(5)
            )
        }
    }

    val rank: Int get() = 1 + ai.count { it.z > z }
    val lap: Int get() = ((z / trackLength).toInt() + 1).coerceIn(1, level.laps)
    val speedPercent: Float get() = (speed / maxSpeed).coerceIn(0f, 1.5f)

    fun update(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        when (phase) {
            Phase.COUNTDOWN -> {
                countdown -= dt
                if (countdown <= 0f) phase = Phase.RUNNING
            }
            Phase.RUNNING -> {
                time += dt
                updatePlayer(dt)
                updateAi(dt)
                collide(dt)
                if (z >= totalDistance) {
                    phase = Phase.FINISHED
                    finishTime = time
                    finishRank = 1 + ai.count { it.z >= totalDistance }
                }
            }
            Phase.FINISHED -> Unit
        }
        shake = (shake - dt).coerceAtLeast(0f)
    }

    private fun updatePlayer(dt: Float) {
        nitroOn = nitroInput && nitro > 0.02f && !brakeInput
        nitro = if (nitroOn) (nitro - nitroDrain * dt).coerceAtLeast(0f)
        else (nitro + 0.06f * dt).coerceAtMost(1f)

        val maxNow = maxSpeed * (if (nitroOn) 1.35f else 1f)
        if (brakeInput) speed -= brakeDecel * dt
        else if (speed < maxNow) speed += accel * (if (nitroOn) 2.2f else 1f) * dt
        else speed -= accel * 0.8f * dt

        val sp = speedPercent.coerceAtMost(1f)
        val curve = track.curveAt(z)
        x += steerInput * steerRate * sp * dt
        x -= curve * 0.45f * speedPercent * speedPercent * dt

        offRoad = abs(x) > 1f
        if (offRoad) {
            val limit = maxSpeed * 0.3f
            if (speed > limit) speed -= (speed - limit) * 2f * dt
            shake = maxOf(shake, 0.05f)
        }
        x = x.coerceIn(-2.4f, 2.4f)
        speed = speed.coerceAtLeast(0f)
        z += speed * dt
        bgScroll -= curve * sp * dt * 0.02f
    }

    private fun updateAi(dt: Float) {
        for (a in ai) {
            val curve = track.curveAt(a.z)
            var target = a.maxSpeed * (1f - abs(curve) * 0.012f)
            val gap = a.z - z
            if (gap > 4000f) target *= 0.94f else if (gap < -4000f) target *= 1.05f
            a.speed += (target - a.speed).coerceIn(-4000f * dt, 4000f * dt)
            a.z += a.speed * dt

            a.laneTimer -= dt
            if (a.laneTimer <= 0f) {
                a.targetX = -0.75f + rnd.nextFloat() * 1.5f
                a.laneTimer = 2f + rnd.nextFloat() * 2f
            }
            val behind = z - a.z
            if (behind in 0f..1500f && abs(a.x - x) < 0.3f) {
                a.targetX = if (a.x >= x) 0.7f else -0.7f
            }
            a.x += (a.targetX - a.x).coerceIn(-0.6f * dt, 0.6f * dt)
        }
    }

    private fun collide(dt: Float) {
        for (a in ai) {
            val dz = a.z - z
            if (abs(dz) < 260f && abs(a.x - x) < 0.28f) {
                if (dz > 0f) {
                    speed = minOf(speed, a.speed * 0.85f)
                    z = minOf(z, a.z - 260f)
                } else {
                    a.speed = minOf(a.speed, speed * 0.9f)
                }
                x += (if (x >= a.x) 1f else -1f) * 0.8f * dt
                shake = 0.25f
            }
        }
    }

    companion object {
        val AI_COLORS = longArrayOf(
            0xFF1E88E5, 0xFFFDD835, 0xFF43A047, 0xFFAB47BC,
            0xFFFB8C00, 0xFFECEFF1, 0xFF00ACC1
        )
    }
}
