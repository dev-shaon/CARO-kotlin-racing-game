package com.caro.racing.game

import com.caro.racing.data.model.Level
import kotlin.random.Random

/** Procedural track: per-segment curvature + roadside decoration, seeded by the level. */
class Track(val curve: FloatArray, val decor: ByteArray, val decorSide: FloatArray) {
    val count: Int get() = curve.size

    fun curveAt(z: Float): Float {
        val i = ((z / SEG_LEN).toInt() % count + count) % count
        return curve[i]
    }

    companion object {
        const val SEG_LEN = 200f

        fun generate(level: Level): Track {
            val rnd = Random(level.seed)
            val n = level.segments
            val curve = FloatArray(n)
            val decor = ByteArray(n)
            val side = FloatArray(n)
            val hard = level.aiDifficulty.coerceIn(0f, 1f)

            var i = 0
            while (i < n) {
                val len = rnd.nextInt(50, 170)
                val r = rnd.nextFloat()
                val mag = when {
                    r < 0.30f -> 0f
                    r < 0.68f -> 2f
                    r < 0.90f -> 3f + hard
                    else -> 4f + 2f * hard
                }
                val dir = if (rnd.nextBoolean()) 1f else -1f
                for (j in 0 until len) {
                    val idx = i + j
                    if (idx >= n) break
                    val t = j / len.toFloat()
                    val ease = minOf(1f, minOf(t, 1f - t) * 6f)
                    curve[idx] = dir * mag * ease
                }
                i += len
            }
            for (k in 0 until n step 3) {
                if (rnd.nextFloat() < 0.6f) {
                    decor[k] = (if (rnd.nextFloat() < 0.75f) 1 else 2).toByte()
                    side[k] = (if (rnd.nextBoolean()) 1f else -1f) * (1.35f + rnd.nextFloat() * 2.6f)
                }
            }
            return Track(curve, decor, side)
        }
    }
}
