package com.caro.racing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caro.racing.data.CarCatalog
import com.caro.racing.data.PartCatalog
import com.caro.racing.data.model.PartCategory
import com.caro.racing.domain.BuildResolver
import com.caro.racing.ui.components.CarPreview
import com.caro.racing.ui.components.CaroButton
import com.caro.racing.ui.components.DiamondChip
import com.caro.racing.ui.components.ScreenBackground
import com.caro.racing.ui.components.StatBar
import com.caro.racing.ui.components.rememberRepo
import com.caro.racing.ui.components.toast
import com.caro.racing.ui.theme.CaroBlue
import com.caro.racing.ui.theme.CaroMuted
import com.caro.racing.ui.theme.CaroPanel
import com.caro.racing.ui.theme.CaroRed
import com.caro.racing.ui.theme.CaroYellow
import com.caro.racing.ui.viewmodel.AppViewModelFactory
import com.caro.racing.ui.viewmodel.GarageTab
import com.caro.racing.ui.viewmodel.GarageViewModel

@Composable
fun GarageScreen(onBack: () -> Unit) {
    val vm: GarageViewModel = viewModel(factory = AppViewModelFactory(rememberRepo()))
    val progress by vm.progress.collectAsState()
    val ui by vm.ui.collectAsState()
    val context = LocalContext.current

    val car = CarCatalog.byId(ui.previewCarId)
    val owned = car.id in progress.ownedCars
    val build = BuildResolver.resolve(car.id, progress)
    val selected = progress.selectedCarId == car.id

    ScreenBackground {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // ---------- left: preview ----------
            Column(Modifier.weight(0.42f).fillMaxHeight()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CaroButton("BACK", onBack, color = Color(0xFF3A3D52))
                    Box(Modifier.weight(1f))
                    DiamondChip(progress.diamonds)
                }
                CarPreview(build, Modifier.fillMaxWidth().weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(car.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text(car.tier.label, color = Color(car.tier.color), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                StatBar("Speed", build.stats.topSpeed)
                StatBar("Accel", build.stats.acceleration)
                StatBar("Handling", build.stats.handling)
                StatBar("Braking", build.stats.braking)
                StatBar("Nitro", build.stats.nitro)
                Box(Modifier.height(8.dp))
                when {
                    !owned -> CaroButton("BUY  \uD83D\uDC8E ${car.price}", { toast(context, vm.buyPreviewCar()) }, Modifier.fillMaxWidth(), color = CaroYellow)
                    selected -> CaroButton("SELECTED", {}, Modifier.fillMaxWidth(), enabled = false)
                    else -> CaroButton("SELECT", { toast(context, vm.selectPreviewCar()) }, Modifier.fillMaxWidth(), color = CaroRed)
                }
            }

            // ---------- right: cars / parts ----------
            Column(Modifier.weight(0.58f).fillMaxHeight()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaroButton("CARS (100)", { vm.setTab(GarageTab.CARS) }, Modifier.weight(1f),
                        color = if (ui.tab == GarageTab.CARS) CaroRed else Color(0xFF3A3D52))
                    CaroButton("PARTS (${PartCatalog.parts.size})", { vm.setTab(GarageTab.PARTS) }, Modifier.weight(1f),
                        color = if (ui.tab == GarageTab.PARTS) CaroRed else Color(0xFF3A3D52))
                }
                Box(Modifier.height(8.dp))
                if (ui.tab == GarageTab.CARS) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(104.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CarCatalog.cars) { c ->
                            val has = c.id in progress.ownedCars
                            Column(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CaroPanel)
                                    .border(2.dp, if (c.id == ui.previewCarId) CaroYellow else Color.Transparent, RoundedCornerShape(12.dp))
                                    .clickable { vm.preview(c.id) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CarPreview(BuildResolver.resolve(c.id, progress), Modifier.fillMaxWidth().height(46.dp))
                                Text(c.name, color = Color.White, fontSize = 11.sp, maxLines = 1)
                                Text(
                                    if (c.id == progress.selectedCarId) "IN USE" else if (has) "Owned" else "\uD83D\uDC8E ${c.price}",
                                    color = if (has) Color(0xFF66BB6A) else Color(0xFF80DEEA), fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                                Text(c.tier.label, color = Color(c.tier.color), fontSize = 9.sp)
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PartCategory.values().toList()) { cat ->
                            CaroButton(cat.label, { vm.setCategory(cat) },
                                color = if (cat == ui.category) CaroBlue else Color(0xFF3A3D52))
                        }
                    }
                    Box(Modifier.height(8.dp))
                    val equippedId = progress.loadouts[car.id]?.get(ui.category.name)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PartCatalog.byCategory(ui.category)) { part ->
                            val has = part.id in progress.ownedParts
                            val equipped = equippedId == part.id
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CaroPanel).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (part.color != 0L) {
                                    Box(Modifier.size(22.dp).background(Color(part.color), RoundedCornerShape(50)).border(1.dp, Color.White, RoundedCornerShape(50)))
                                    Box(Modifier.size(8.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(part.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(PartCatalog.bonusText(part), color = CaroMuted, fontSize = 11.sp)
                                }
                                when {
                                    !has -> CaroButton("\uD83D\uDC8E ${part.price}", { toast(context, vm.buyPart(part)) }, color = CaroYellow)
                                    equipped -> CaroButton("REMOVE", { vm.unequip(part) }, color = Color(0xFF3A3D52))
                                    else -> CaroButton("EQUIP", { toast(context, vm.equip(part)) }, color = CaroRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
