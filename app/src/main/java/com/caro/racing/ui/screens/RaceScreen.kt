package com.caro.racing.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caro.racing.data.model.LevelType
import com.caro.racing.game.drawRace
import com.caro.racing.ui.components.CaroButton
import com.caro.racing.ui.components.HudChip
import com.caro.racing.ui.components.StarsRow
import com.caro.racing.ui.components.rememberRepo
import com.caro.racing.ui.theme.CaroBlue
import com.caro.racing.ui.theme.CaroPanel
import com.caro.racing.ui.theme.CaroRed
import com.caro.racing.ui.theme.CaroYellow
import com.caro.racing.ui.viewmodel.AppViewModelFactory
import com.caro.racing.ui.viewmodel.RaceViewModel

private fun fmt(t: Float): String {
    val m = (t / 60f).toInt()
    return "%d:%05.2f".format(m, t - m * 60f)
}

@Composable
fun RaceScreen(levelId: Int, onExit: () -> Unit, onNext: (Int) -> Unit) {
    val vm: RaceViewModel = viewModel(key = "race_$levelId", factory = AppViewModelFactory(rememberRepo(), levelId))
    val ui by vm.ui.collectAsState()

    // game loop: one tick per display frame
    LaunchedEffect(vm) {
        var last = 0L
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            if (last != 0L) vm.onFrame((now - last) / 1_000_000_000f)
            last = now
        }
    }

    // auto-pause when the app goes to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_PAUSE) vm.pause() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    BackHandler { vm.togglePause() }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Canvas(Modifier.fillMaxSize()) {
            ui.tick // read state so the canvas redraws every frame
            drawRace(vm.engine)
        }

        // ---- HUD ----
        Row(
            Modifier.fillMaxWidth().safeDrawingPadding().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.level.type != LevelType.TIME_TRIAL) HudChip("P${ui.rank}/${ui.racers}")
                HudChip("LAP ${ui.lap}/${ui.laps}")
                HudChip(fmt(ui.time))
                if (vm.level.type == LevelType.TIME_TRIAL) HudChip("TARGET ${fmt(vm.level.targetTimeSec)}")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                HudChip("${ui.speedKmh} km/h")
                CaroButton("II", { vm.pause() }, Modifier.width(56.dp), color = Color(0xAA0B0D1A))
            }
        }

        if (ui.bigText.isNotEmpty()) {
            Text(
                ui.bigText, color = CaroYellow, fontSize = 96.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // ---- controls ----
        Row(
            Modifier.align(Alignment.BottomStart).safeDrawingPadding().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HoldButton("\u25C0", Modifier.size(84.dp), { vm.setLeft(it) })
            HoldButton("\u25B6", Modifier.size(84.dp), { vm.setRight(it) })
        }
        Column(
            Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.width(170.dp).height(10.dp).background(Color(0x99000000), RoundedCornerShape(6.dp))
            ) {
                Box(
                    Modifier.fillMaxHeight().fillMaxWidth(ui.nitro.coerceIn(0.01f, 1f))
                        .background(Brush.horizontalGradient(listOf(CaroBlue, Color(0xFFB388FF))), RoundedCornerShape(6.dp))
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                HoldButton("BRAKE", Modifier.size(width = 96.dp, height = 84.dp), { vm.setBrake(it) }, CaroRed)
                HoldButton("NITRO", Modifier.size(width = 96.dp, height = 84.dp), { vm.setNitro(it) }, CaroBlue)
            }
        }

        // ---- pause ----
        if (ui.paused && ui.result == null) {
            Overlay {
                Text("PAUSED", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                CaroButton("RESUME", { vm.resume() }, Modifier.width(220.dp))
                CaroButton("RESTART", { vm.restart() }, Modifier.width(220.dp), color = CaroBlue)
                CaroButton("QUIT", onExit, Modifier.width(220.dp), color = Color(0xFF3A3D52))
            }
        }

        // ---- result ----
        ui.result?.let { r ->
            Overlay {
                Text(if (r.win) "VICTORY!" else "DEFEAT", color = if (r.win) CaroYellow else CaroRed,
                    fontSize = 32.sp, fontWeight = FontWeight.Black)
                StarsRow(r.stars, 30)
                if (vm.level.type != LevelType.TIME_TRIAL) {
                    Text("Position: ${r.rank}", color = Color.White, fontSize = 16.sp)
                }
                Text("Time: ${fmt(r.time)}", color = Color.White, fontSize = 16.sp)
                if (r.win) {
                    Text("+${r.reward.diamonds} \uD83D\uDC8E", color = Color(0xFF80DEEA), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (r.reward.mapCompleted) Text("Map complete! Next map unlocked", color = CaroYellow, fontSize = 14.sp, textAlign = TextAlign.Center)
                } else {
                    Text("Finish in the top 3 to win", color = Color(0xFFB0B3C6), fontSize = 14.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (r.nextLevelId != null) CaroButton("NEXT", { onNext(r.nextLevelId) }, Modifier.width(120.dp))
                    CaroButton("RETRY", { vm.restart() }, Modifier.width(120.dp), color = CaroBlue)
                    CaroButton("MENU", onExit, Modifier.width(120.dp), color = Color(0xFF3A3D52))
                }
            }
        }
    }
}

@Composable
private fun Overlay(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xBB000000)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.background(CaroPanel, RoundedCornerShape(20.dp)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) { content() }
    }
}

/** A button that reports held / released state; each instance handles its own pointer (multi-touch safe). */
@Composable
private fun HoldButton(label: String, modifier: Modifier, onHold: (Boolean) -> Unit, color: Color = Color(0xFF2A2E48)) {
    var pressed by remember { mutableStateOf(false) }
    val cb by rememberUpdatedState(onHold)
    Box(
        modifier
            .background(if (pressed) color.copy(alpha = 1f) else color.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    pressed = true
                    cb(true)
                    waitForUpOrCancellation()
                    pressed = false
                    cb(false)
                }
            },
        contentAlignment = Alignment.Center
    ) { Text(label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
}
