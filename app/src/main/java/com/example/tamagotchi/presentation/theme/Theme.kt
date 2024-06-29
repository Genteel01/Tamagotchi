package com.example.tamagotchi.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.ButtonBorder
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.ChipBorder
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

@Composable
fun myOutlinedButtonBorder(): ButtonBorder {
    return ButtonDefaults.outlinedButtonBorder(
        borderColor = MaterialTheme.colors.primaryVariant,
        borderWidth = 1.5.dp
    )
}

@Composable
fun myOutlinedChipBorder() : ChipBorder {
    return ChipDefaults.outlinedChipBorder(
        borderColor = MaterialTheme.colors.primaryVariant,
        borderWidth = 1.5.dp
    )
}
@Composable
fun TamagotchiTheme(
    content: @Composable () -> Unit
) {
    /**
     * Empty theme to customize for your app.
     * See: https://developer.android.com/jetpack/compose/designsystems/custom
     */
    MaterialTheme(
        content = content,
        colors = Colors(background = Color(0xFF9CA04C), primaryVariant = Color.Black, onBackground = Color.Black)
    )
}