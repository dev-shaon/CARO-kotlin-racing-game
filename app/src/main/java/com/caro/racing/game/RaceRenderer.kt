package com.caro.racing.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.caro.racing.data.model.Decor
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/**
 * Pseudo-3D renderer: projects road segments with a perspective camera
 * (classic "outrun" technique) and draws far-to-near.
 */
private const val DRAW = 100
private const val CAM_H = 1000f
private const val CAM_DEPTH = 0.84f
private const val ROAD_W = 1300f
private const val CAM_BACK = CAM_H * CAM_DEPTH
private const val CAR_K = 0.31f

private val sx = FloatArray(DRAW + 2)
private val sy = FloatArray(DRAW + 2)
private val sw = FloatArray(DRAW + 2)
private val quad = Path()

private class Vis(val ai: AiCar, val i: Int, val f: Float, val dz: Float)

private fun DrawScope.quadPath(x1: Float, y1: Float, w1: Float, x2: Float, y2: Float, w2: Float, c: Color) {
    quad.reset()
    quad.moveTo(x1 - w1, y1)
    quad.lineTo(x1 + w1, y1)
    quad.lineTo(x2 + w2, y2)
    quad.lineTo(x2 - w2, y2)
    quad.close()
    drawPath(quad, c)
}

fun DrawScope.drawRace(e: RaceEngine) {
    val w = size.width
    val h = size.height
    val th = e.theme
    val horizon = h * 0.42f
    val track = e.track
    val n = track.count

    // ---- sky, sun, parallax mountains ----
    drawRect(
        Brush.verticalGradient(listOf(Color(th.skyTop), Color(th.skyBottom)), startY = 0f, endY = horizon),
        size = Size(w, horizon + 2f)
    )
    drawCircle(Color(0xFFFFF3B0).copy(alpha = 0.85f), h * 0.07f, Offset(w * 0.78f, h * 0.15f))
    drawMountains(e, w, horizon, 0.55f, 0.22f, 0.0045f, Color(th.mountain).copy(alpha = 0.55f))
    drawMountains(e, w, horizon, 1f, 0.14f, 0.0075f, Color(th.mountain))
    drawRect(Color(th.grassA), Offset(0f, horizon), Size(w, h - horizon))

    // ---- projection ----
    val posZ = e.z % e.trackLength
    val baseIdx = (posZ / Track.SEG_LEN).toInt()
    val basePct = (posZ % Track.SEG_LEN) / Track.SEG_LEN
    var x = 0f
    var dx = -(track.curve[baseIdx % n] * basePct)
    for (i in 0..DRAW) {
        val relZ = (i - basePct) * Track.SEG_LEN + CAM_BACK
        val sc = CAM_DEPTH / relZ
        sx[i] = w / 2f + sc * (x - e.x * ROAD_W) * w / 2f
        sy[i] = horizon + sc * CAM_H * (h - horizon)
        sw[i] = sc * ROAD_W * w / 2f
        x += dx
        dx += track.curve[(baseIdx + i) % n]
    }

    // ---- AI cars bucketed by segment ----
    val vis = ArrayList<Vis>(e.ai.size)
    for (a in e.ai) {
        val dz = a.z - e.z
        if (dz < -500f || dz > (DRAW - 2) * Track.SEG_LEN) continue
        val k = (dz + basePct * Track.SEG_LEN) / Track.SEG_LEN
        val i = floor(k).toInt().coerceIn(0, DRAW - 1)
        vis.add(Vis(a, i, k - i, dz))
    }
    vis.sortByDescending { it.i }
    var vp = 0

    // ---- draw far to near ----
    for (i in DRAW - 1 downTo 0) {
        val idx = (baseIdx + i) % n
        val stripe = (idx / 3) % 2 == 0
        val y1 = sy[i]
        val y2 = sy[i + 1]
        if (y1 > y2) {
            drawRect(Color(if (stripe) th.grassA else th.grassB), Offset(0f, y2), Size(w, y1 - y2 + 1f))
            quadPath(sx[i], y1, sw[i] * 1.14f, sx[i + 1], y2, sw[i + 1] * 1.14f, Color(if (stripe) th.rumbleA else th.rumbleB))
            quadPath(sx[i], y1, sw[i], sx[i + 1], y2, sw[i + 1], Color(if (stripe) th.roadA else th.roadB))
            if (stripe) {
                for (l in floatArrayOf(-0.34f, 0.34f)) {
                    quadPath(
                        sx[i] + sw[i] * l, y1, sw[i] * 0.02f,
                        sx[i + 1] + sw[i + 1] * l, y2, sw[i + 1] * 0.02f, Color(th.lane)
                    )
                }
            }
            if (idx < 4) {
                for (k in 0 until 8) {
                    val a0 = -1f + 2f * k / 8f
                    val a1 = -1f + 2f * (k + 1) / 8f
                    val c = if ((k + idx) % 2 == 0) Color.White else Color.Black
                    quad.reset()
                    quad.moveTo(sx[i] + sw[i] * a0, y1); quad.lineTo(sx[i] + sw[i] * a1, y1)
                    quad.lineTo(sx[i + 1] + sw[i + 1] * a1, y2); quad.lineTo(sx[i + 1] + sw[i + 1] * a0, y2)
                    quad.close()
                    drawPath(quad, c)
                }
            }
        }

        // roadside decoration
        val d = track.decor[idx].toInt()
        if (d != 0 && sw[i] > 3f && y1 > horizon) {
            val kind = if (d == 1) th.primary else th.secondary
            drawDecor(kind, sx[i] + sw[i] * track.decorSide[idx], y1, sw[i] * 0.55f)
        }

        // AI cars on this segment
        while (vp < vis.size && vis[vp].i >= i) {
            val v = vis[vp]
            val sc = CAM_DEPTH / (v.dz + CAM_BACK)
            val cw = sc * ROAD_W * w / 2f
            val cxp = sx[i] + (sx[i + 1] - sx[i]) * v.f + cw * v.ai.x
            val cyp = horizon + sc * CAM_H * (h - horizon)
            drawCarRear(cxp, cyp, cw * CAR_K * 2.2f, v.ai.color, v.ai.shape, braking = false)
            vp++
        }
    }

    // ---- haze at the horizon ----
    drawRect(
        Brush.verticalGradient(
            listOf(Color(th.skyBottom).copy(alpha = 0.9f), Color.Transparent),
            startY = horizon - 4f, endY = horizon + h * 0.14f
        ),
        Offset(0f, horizon - 4f), Size(w, h * 0.14f + 4f)
    )

    // ---- weather ----
    if (th.snow) drawSnow(w, h)

    // ---- speed lines while on nitro ----
    if (e.nitroOn) {
        val t = System.nanoTime() / 1e9f
        for (k in 0 until 18) {
            val ang = (k * 20f + t * 40f) * 0.0174533f
            val c = Offset(w / 2f, horizon)
            val dirX = kotlin.math.cos(ang); val dirY = sin(ang).let { abs(it) * 0.6f + 0.15f }
            drawLine(Color.White.copy(alpha = 0.25f), Offset(c.x + dirX * w * 0.25f, c.y + dirY * h * 0.2f),
                Offset(c.x + dirX * w * 0.6f, c.y + dirY * h * 0.8f), strokeWidth = 2f)
        }
    }

    // ---- player car ----
    val shakeX = if (e.shake > 0f) sin(System.nanoTime() / 2e7f) * w * 0.004f else 0f
    val carW = w * 0.2f
    val carBottom = h * 0.95f
    rotate(degrees = e.steerInput * 4f * e.speedPercent.coerceAtMost(1f), pivot = Offset(w / 2f, carBottom)) {
        drawCarRear(
            w / 2f + shakeX, carBottom, carW, e.build.bodyColor, e.build.car.shape,
            e.build.spoiler, e.build.kit, e.build.rimColor, braking = e.brakeInput, nitro = e.nitroOn
        )
    }
}

private fun DrawScope.drawMountains(e: RaceEngine, w: Float, horizon: Float, ampK: Float, hK: Float, freq: Float, color: Color) {
    val off = e.bgScroll * w
    val amp = size.height * hK * ampK
    quad.reset()
    quad.moveTo(0f, horizon)
    var px = 0f
    while (px <= w + 24f) {
        val u = (px + off) * freq
        val peak = abs(sin(u * 3.1f)) * 0.7f + abs(sin(u * 7.3f + 1f)) * 0.3f
        quad.lineTo(px, horizon - amp * (0.25f + peak * 0.75f))
        px += 24f
    }
    quad.lineTo(w + 24f, horizon)
    quad.close()
    drawPath(quad, color)
}

private fun DrawScope.drawSnow(w: Float, h: Float) {
    val t = System.nanoTime() / 1e9f
    for (i in 0 until 70) {
        val fx = (i * 131f + sin(t + i) * 20f).mod(w)
        val fy = (t * 110f * (0.6f + (i % 5) * 0.15f) + i * 53f).mod(h)
        drawCircle(Color.White.copy(alpha = 0.85f), 1.5f + (i % 3), Offset(fx, fy))
    }
}

private fun DrawScope.drawDecor(kind: Decor, x: Float, groundY: Float, s: Float) {
    when (kind) {
        Decor.JUNGLE_TREE -> {
            drawRect(Color(0xFF5D4037), Offset(x - s * 0.06f, groundY - s * 0.5f), Size(s * 0.12f, s * 0.5f))
            drawCircle(Color(0xFF1B5E20), s * 0.34f, Offset(x, groundY - s * 0.7f))
            drawCircle(Color(0xFF2E7D32), s * 0.24f, Offset(x - s * 0.14f, groundY - s * 0.82f))
        }
        Decor.BUSH -> {
            drawCircle(Color(0xFF33691E), s * 0.2f, Offset(x, groundY - s * 0.14f))
            drawCircle(Color(0xFF558B2F), s * 0.14f, Offset(x + s * 0.16f, groundY - s * 0.1f))
        }
        Decor.PINE, Decor.SNOW_PINE -> {
            val c1 = if (kind == Decor.PINE) Color(0xFF1B5E20) else Color(0xFF2E5E4E)
            drawRect(Color(0xFF4E342E), Offset(x - s * 0.04f, groundY - s * 0.2f), Size(s * 0.08f, s * 0.2f))
            for (k in 0 until 3) {
                val base = groundY - s * (0.15f + k * 0.28f)
                val half = s * (0.3f - k * 0.07f)
                quad.reset()
                quad.moveTo(x - half, base); quad.lineTo(x + half, base); quad.lineTo(x, base - s * 0.42f); quad.close()
                drawPath(quad, c1)
                if (kind == Decor.SNOW_PINE) {
                    quad.reset()
                    quad.moveTo(x - half * 0.45f, base - s * 0.23f); quad.lineTo(x + half * 0.45f, base - s * 0.23f)
                    quad.lineTo(x, base - s * 0.42f); quad.close()
                    drawPath(quad, Color.White)
                }
            }
        }
        Decor.CACTUS -> {
            val g = Color(0xFF2E7D32)
            drawRect(g, Offset(x - s * 0.06f, groundY - s * 0.7f), Size(s * 0.12f, s * 0.7f))
            drawRect(g, Offset(x - s * 0.22f, groundY - s * 0.45f), Size(s * 0.16f, s * 0.07f))
            drawRect(g, Offset(x - s * 0.22f, groundY - s * 0.58f), Size(s * 0.07f, s * 0.15f))
            drawRect(g, Offset(x + s * 0.06f, groundY - s * 0.35f), Size(s * 0.16f, s * 0.07f))
            drawRect(g, Offset(x + s * 0.15f, groundY - s * 0.5f), Size(s * 0.07f, s * 0.16f))
        }
        Decor.ROCK -> {
            quad.reset()
            quad.moveTo(x - s * 0.3f, groundY); quad.lineTo(x - s * 0.16f, groundY - s * 0.26f)
            quad.lineTo(x + s * 0.08f, groundY - s * 0.32f); quad.lineTo(x + s * 0.3f, groundY); quad.close()
            drawPath(quad, Color(0xFF78797F))
        }
    }
}
