package com.caro.racing.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caro.racing.R
import com.caro.racing.data.repository.GameRepository
import com.caro.racing.ui.components.CaroButton
import com.caro.racing.ui.components.DiamondChip
import com.caro.racing.ui.components.ScreenBackground
import com.caro.racing.ui.components.rememberRepo
import com.caro.racing.ui.components.toast
import com.caro.racing.ui.theme.CaroBlue
import com.caro.racing.ui.theme.CaroYellow
import com.caro.racing.ui.viewmodel.AppViewModelFactory
import com.caro.racing.ui.viewmodel.HomeViewModel

@Composable
fun MenuScreen(onPlay: () -> Unit, onGarage: () -> Unit) {
    val vm: HomeViewModel = viewModel(factory = AppViewModelFactory(rememberRepo()))
    val progress by vm.progress.collectAsState()
    val context = LocalContext.current
    val canClaim = vm.canClaimDaily(progress)

    ScreenBackground {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.caro_logo), contentDescription = "CARO",
                modifier = Modifier.weight(1.3f).fillMaxHeight().padding(8.dp),
                contentScale = ContentScale.Fit
            )
            Column(
                Modifier.weight(1f).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CaroButton("PLAY", onPlay, Modifier.fillMaxWidth())
                CaroButton("GARAGE", onGarage, Modifier.fillMaxWidth(), color = CaroBlue)
                CaroButton(
                    if (canClaim) "DAILY REWARD  +${GameRepository.DAILY_REWARD} \uD83D\uDC8E" else "DAILY REWARD CLAIMED",
                    onClick = {
                        val got = vm.claimDaily()
                        toast(context, if (got > 0) "+$got diamonds!" else "Come back tomorrow")
                    },
                    modifier = Modifier.fillMaxWidth(), color = CaroYellow, enabled = canClaim
                )
            }
        }
        DiamondChip(progress.diamonds, Modifier.align(Alignment.TopEnd))
    }
}
