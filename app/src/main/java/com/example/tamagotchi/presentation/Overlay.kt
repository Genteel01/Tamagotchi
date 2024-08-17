package com.example.tamagotchi.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Text
import kotlin.math.ceil

@Composable
fun Overlay(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        val screenHeight = LocalConfiguration.current.screenHeightDp

        val lineHeight = 4.dp
        val lines = ceil(screenHeight / lineHeight.value).toInt()

        for(i in 0..lines) {
            Text("", Modifier.height(lineHeight).fillMaxWidth().border(0.4.dp, Color.Black.copy(0.5f)).padding(0.dp, lineHeight - 1.dp))
        }
    }
}