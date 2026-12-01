package com.caro.racing.ui.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caro.racing.CaroApp
import com.caro.racing.data.model.CarBuild
import com.caro.racing.data.repository.GameRepository
import com.caro.racing.game.drawCarRear
import com.caro.racing.ui.theme.CaroDark
import com.caro.racing.ui.theme.CaroMuted
import com.caro.racing.ui.theme.CaroRed
import com.caro.racing.ui.theme.CaroYellow

@Composable
fun rememberRepo(): GameRepository = (LocalContext.current.applicationContext as CaroApp).repository

fun toast(context: android.content.Context, msg: String) =
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

@Composable
fun ScreenBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B2140), CaroDark)))
            .safeDrawingPadding()
            .padding(12.dp),
        content = content
    )
}

@Composable
fun CaroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = CaroRed,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF3A3D52),
            disabledContentColor = CaroMuted
        )
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}

@Composable
fun DiamondChip(amount: Int, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(Color(0xFF0F1226), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("\uD83D\uDC8E", fontSize = 16.sp)
        Text(" $amount", color = Color(0xFF80DEEA), fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun StarsRow(stars: Int, size: Int = 14) {
    Row {
        for (i in 0 until 3) {
            Text("\u2605", fontSize = size.sp, color = if (i < stars) CaroYellow else Color(0xFF4A4E66))
        }
    }
}

@Composable
fun StatBar(label: String, value: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = CaroMuted, fontSize = 11.sp, modifier = Modifier.width(70.dp))
        Box(
            Modifier
                .weight(1f)
                .height(7.dp)
                .background(Color(0xFF2A2E48), RoundedCornerShape(4.dp))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value / 130f).coerceIn(0.02f, 1f))
                    .background(Brush.horizontalGradient(listOf(CaroRed, CaroYellow)), RoundedCornerShape(4.dp))
            )
        }
        Text("$value", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(32.dp).padding(start = 6.dp))
    }
}

/** Static preview of a car (used in the garage + car grid). */
@Composable
fun CarPreview(build: CarBuild, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawOval(
            Brush.radialGradient(
                listOf(Color(0xFF3A4BA0).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w / 2f, h * 0.82f), radius = w * 0.5f
            ),
            topLeft = Offset(w * 0.05f, h * 0.62f), size = androidx.compose.ui.geometry.Size(w * 0.9f, h * 0.36f)
        )
        val cw = minOf(w * 0.62f, h * 1.25f)
        drawCarRear(
            w / 2f, h * 0.86f, cw, build.bodyColor, build.car.shape,
            build.spoiler, build.kit, build.rimColor
        )
    }
}

@Composable
fun HudChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(Color(0xAA0B0D1A), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
fun Dot(color: Color, size: Int = 14) {
    Box(Modifier.size(size.dp).background(color, RoundedCornerShape(50)))
}
