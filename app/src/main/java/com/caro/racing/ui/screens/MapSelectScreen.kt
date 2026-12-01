package com.caro.racing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caro.racing.data.LevelCatalog
import com.caro.racing.data.MapThemes
import com.caro.racing.ui.components.CaroButton
import com.caro.racing.ui.components.DiamondChip
import com.caro.racing.ui.components.ScreenBackground
import com.caro.racing.ui.components.rememberRepo
import com.caro.racing.ui.theme.CaroMuted
import com.caro.racing.ui.theme.CaroYellow
import com.caro.racing.ui.viewmodel.AppViewModelFactory
import com.caro.racing.ui.viewmodel.HomeViewModel

@Composable
fun MapSelectScreen(onBack: () -> Unit, onMap: (Int) -> Unit) {
    val vm: HomeViewModel = viewModel(factory = AppViewModelFactory(rememberRepo()))
    val progress by vm.progress.collectAsState()

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CaroButton("BACK", onBack, Modifier.padding(end = 12.dp), color = Color(0xFF3A3D52))
                Text("SELECT MAP", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                DiamondChip(progress.diamonds)
            }
            Row(
                Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (info in LevelCatalog.maps) {
                    val theme = MapThemes.byId(info.id)
                    val unlocked = progress.unlockedLevel >= info.firstLevel
                    val stars = progress.stars.filterKeys { it in info.firstLevel..info.lastLevel }.values.sum()
                    val cleared = progress.stars.keys.count { it in info.firstLevel..info.lastLevel }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(Color(theme.skyTop), Color(theme.grassA))))
                            .clickable(enabled = unlocked) { onMap(info.id) }
                    ) {
                        Column(
                            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                .background(Color(0xCC0B0D1A)).padding(10.dp)
                        ) {
                            Text(info.name.uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(theme.tagline, color = CaroMuted, fontSize = 11.sp, maxLines = 2)
                            Text(
                                if (unlocked) "$cleared/25 cleared   \u2605 $stars/75" else "Locked \u2013 clear level ${info.firstLevel - 1}",
                                color = if (unlocked) CaroYellow else CaroMuted, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!unlocked) {
                            Box(Modifier.fillMaxSize().background(Color(0x88000000)), contentAlignment = Alignment.Center) {
                                Text("\uD83D\uDD12", fontSize = 40.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
