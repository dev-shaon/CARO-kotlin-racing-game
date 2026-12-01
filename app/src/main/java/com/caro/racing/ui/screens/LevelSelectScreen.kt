package com.caro.racing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caro.racing.data.CarCatalog
import com.caro.racing.data.LevelCatalog
import com.caro.racing.data.MapThemes
import com.caro.racing.data.model.LevelType
import com.caro.racing.ui.components.CaroButton
import com.caro.racing.ui.components.DiamondChip
import com.caro.racing.ui.components.ScreenBackground
import com.caro.racing.ui.components.StarsRow
import com.caro.racing.ui.components.rememberRepo
import com.caro.racing.ui.theme.CaroBlue
import com.caro.racing.ui.theme.CaroMuted
import com.caro.racing.ui.theme.CaroPanel
import com.caro.racing.ui.theme.CaroRed
import com.caro.racing.ui.viewmodel.AppViewModelFactory
import com.caro.racing.ui.viewmodel.HomeViewModel

@Composable
fun LevelSelectScreen(mapId: Int, onBack: () -> Unit, onGarage: () -> Unit, onLevel: (Int) -> Unit) {
    val vm: HomeViewModel = viewModel(factory = AppViewModelFactory(rememberRepo()))
    val progress by vm.progress.collectAsState()
    val theme = MapThemes.byId(mapId)
    val car = CarCatalog.byId(progress.selectedCarId)

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CaroButton("BACK", onBack, Modifier.padding(end = 12.dp), color = Color(0xFF3A3D52))
                Text(theme.name.uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                CaroButton("CAR: ${car.name}", onGarage, Modifier.padding(end = 12.dp), color = CaroBlue)
                DiamondChip(progress.diamonds)
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(92.dp),
                modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LevelCatalog.levelsOf(mapId)) { level ->
                    val unlocked = level.id <= progress.unlockedLevel
                    val stars = progress.stars[level.id] ?: 0
                    Column(
                        Modifier
                            .height(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (!unlocked) Color(0xFF14172A) else if (level.type == LevelType.BOSS) Color(0xFF5B1A24) else CaroPanel)
                            .clickable(enabled = unlocked) { onLevel(level.id) }
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(if (unlocked) "${level.id}" else "\uD83D\uDD12", color = if (unlocked) Color.White else CaroMuted,
                            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        if (unlocked) {
                            Text(level.type.label, color = if (level.type == LevelType.BOSS) CaroRed else CaroMuted, fontSize = 10.sp)
                            StarsRow(stars, 13)
                        }
                    }
                }
            }
        }
    }
}
