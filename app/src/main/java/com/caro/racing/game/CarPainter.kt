package com.caro.racing.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp

private val carPath = Path()

private val kitAccent = longArrayOf(
    0xFF000000, 0xFFFFFFFF, 0xFFFFC107, 0xFF29B6F6, 0xFFE53935,
    0xFF76FF03, 0xFFFF9100, 0xFFAA00FF, 0xFFFF4081, 0xFF00E5FF, 0xFFFFFFFF
)

/**
 * Draws a car seen from behind. `width` is the car's pixel width, (cx, bottom) the bottom-centre.
 * spoiler / kit = 0 means none; 1..10 select variants bought in the garage.
 */
fun DrawScope.drawCarRear(
    cx: Float,
    bottom: Float,
    width: Float,
    bodyColor: Long,
    shape: Int,
    spoiler: Int = 0,
    kit: Int = 0,
    rimColor: Long = 0xFF9AA0A6,
    braking: Boolean = false,
    nitro: Boolean = false
) {
    val w = width
    val h = w * (0.40f - shape * 0.02f)
    val body = Color(bodyColor)
    val dark = lerp(body, Color.Black, 0.35f)
    val glass = Color(0xFF14202C)

    // shadow
    drawOval(Color.Black.copy(alpha = 0.35f), Offset(cx - w * 0.52f, bottom - h * 0.08f), Size(w * 1.04f, h * 0.18f))

    // nitro flames
    if (nitro) {
        for (s in intArrayOf(-1, 1)) {
            val fx = cx + s * w * 0.22f
            carPath.reset()
            carPath.moveTo(fx - w * 0.06f, bottom - h * 0.16f)
            carPath.lineTo(fx + w * 0.06f, bottom - h * 0.16f)
            carPath.lineTo(fx, bottom + h * 0.55f)
            carPath.close()
            drawPath(carPath, Color(0xFFFF9100))
            carPath.reset()
            carPath.moveTo(fx - w * 0.03f, bottom - h * 0.16f)
            carPath.lineTo(fx + w * 0.03f, bottom - h * 0.16f)
            carPath.lineTo(fx, bottom + h * 0.30f)
            carPath.close()
            drawPath(carPath, Color(0xFF40C4FF))
        }
    }

    // wheels
    val ww = w * 0.17f
    val wh = h * 0.58f
    for (s in intArrayOf(-1, 1)) {
        val wx = if (s < 0) cx - w * 0.5f else cx + w * 0.5f - ww
        drawRoundRect(Color(0xFF101114), Offset(wx, bottom - wh), Size(ww, wh), CornerRadius(ww * 0.25f))
        drawRect(Color(rimColor), Offset(wx + ww * 0.38f, bottom - wh * 0.72f), Size(ww * 0.24f, wh * 0.44f))
    }

    // lower body
    val bodyTop = bottom - h * 0.68f
    val bodyH = h * 0.56f
    drawRoundRect(body, Offset(cx - w * 0.46f, bodyTop), Size(w * 0.92f, bodyH), CornerRadius(w * 0.07f))

    // cabin
    val cabinTop = bodyTop - h * (0.42f - shape * 0.02f)
    val cl = w * (0.36f - shape * 0.01f)
    val ct = w * (0.25f - shape * 0.01f)
    carPath.reset()
    carPath.moveTo(cx - cl, bodyTop + h * 0.02f)
    carPath.lineTo(cx - ct, cabinTop)
    carPath.lineTo(cx + ct, cabinTop)
    carPath.lineTo(cx + cl, bodyTop + h * 0.02f)
    carPath.close()
    drawPath(carPath, lerp(body, Color.Black, 0.2f))
    carPath.reset()
    carPath.moveTo(cx - cl * 0.86f, bodyTop - h * 0.01f)
    carPath.lineTo(cx - ct * 0.86f, cabinTop + h * 0.05f)
    carPath.lineTo(cx + ct * 0.86f, cabinTop + h * 0.05f)
    carPath.lineTo(cx + cl * 0.86f, bodyTop - h * 0.01f)
    carPath.close()
    drawPath(carPath, glass)

    // body kit accent stripe
    if (kit > 0) {
        drawRect(Color(kitAccent[kit.coerceIn(0, 10)]), Offset(cx - w * 0.46f, bodyTop + bodyH * 0.12f), Size(w * 0.92f, h * 0.035f))
        drawRect(Color(0xFF111111), Offset(cx - w * 0.49f, bottom - h * 0.26f), Size(w * 0.98f, h * 0.10f))
    }

    // tail lights
    val lightColor = if (braking) Color(0xFFFF5252) else Color(0xFFC62828)
    for (s in intArrayOf(-1, 1)) {
        val lx = if (s < 0) cx - w * 0.43f else cx + w * 0.43f - w * 0.22f
        drawRoundRect(lightColor, Offset(lx, bodyTop + bodyH * 0.22f), Size(w * 0.22f, h * 0.11f), CornerRadius(h * 0.04f))
    }

    // bumper + plate + exhausts
    drawRect(dark, Offset(cx - w * 0.42f, bottom - h * 0.22f), Size(w * 0.84f, h * 0.12f))
    drawRect(Color(0xFFF5F5F5), Offset(cx - w * 0.07f, bodyTop + bodyH * 0.55f), Size(w * 0.14f, h * 0.07f))
    for (s in intArrayOf(-1, 1)) {
        drawCircle(Color(0xFF2B2B2B), w * 0.025f, Offset(cx + s * w * 0.2f, bottom - h * 0.15f))
    }

    // spoiler
    if (spoiler > 0) {
        val sw = w * (0.58f + 0.045f * spoiler).coerceAtMost(1.0f)
        val wingY = cabinTop + h * 0.02f - h * 0.012f * spoiler
        val wingH = h * (0.05f + 0.004f * spoiler)
        drawRect(Color(0xFF1B1B1B), Offset(cx - w * 0.2f, wingY + wingH), Size(w * 0.03f, bodyTop - wingY - wingH + h * 0.05f))
        drawRect(Color(0xFF1B1B1B), Offset(cx + w * 0.17f, wingY + wingH), Size(w * 0.03f, bodyTop - wingY - wingH + h * 0.05f))
        drawRoundRect(Color(0xFF111111), Offset(cx - sw / 2, wingY), Size(sw, wingH), CornerRadius(wingH * 0.3f))
        drawRect(body, Offset(cx - sw / 2, wingY - wingH * 0.5f), Size(w * 0.025f, wingH * 2f))
        drawRect(body, Offset(cx + sw / 2 - w * 0.025f, wingY - wingH * 0.5f), Size(w * 0.025f, wingH * 2f))
    }
}
