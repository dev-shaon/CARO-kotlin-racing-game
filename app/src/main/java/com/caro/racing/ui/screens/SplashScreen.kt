package com.caro.racing.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.caro.racing.R
import com.caro.racing.ui.theme.CaroDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1600)
        onDone()
    }
    Box(Modifier.fillMaxSize().background(CaroDark), contentAlignment = Alignment.Center) {
        Image(
            painterResource(R.drawable.caro_logo), contentDescription = "CARO",
            modifier = Modifier.fillMaxHeight().padding(24.dp), contentScale = ContentScale.Fit
        )
    }
}
