package com.example.tamagotchi.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
fun RoundBoxInset(content: @Composable () -> Unit = {}) {
    BoxWithConstraints {
        val horizontalPadding = (maxWidth.value - (maxWidth.value / 2.0 * sqrt(2.0))) / 2.0
        val verticalPadding = (maxHeight.value - (maxHeight.value / 2.0 * sqrt(2.0))) / 2.0

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding.dp, vertical = verticalPadding.dp)
        ) {
            content()
        }
    }
}