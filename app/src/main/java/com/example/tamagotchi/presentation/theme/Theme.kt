package com.example.tamagotchi.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.ButtonBorder
import androidx.wear.compose.material.ButtonColors
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.ChipBorder
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.ContentAlpha
import androidx.wear.compose.material.MaterialTheme

@Composable
fun myOutlinedButtonBorder(): ButtonBorder {
    return ButtonDefaults.outlinedButtonBorder(
        borderColor = MaterialTheme.colors.primary,
        disabledBorderColor = MaterialTheme.colors.primaryVariant,
        borderWidth = 1.5.dp
    )
}

@Composable
fun myOutlinedButtonColours(): ButtonColors {
    return ButtonDefaults.buttonColors(
        backgroundColor = Color.Transparent,
        disabledBackgroundColor = Color.Transparent,
    )
}

@Composable
fun myOutlinedChipBorder() : ChipBorder {
    return ChipDefaults.outlinedChipBorder(
        borderColor = MaterialTheme.colors.primary,
        disabledBorderColor = MaterialTheme.colors.primaryVariant,
        borderWidth = 1.5.dp
    )
}
@Composable
fun TamagotchiTheme(
    content: @Composable () -> Unit
) {
    /**
     * Pip boy color palette: https://www.color-hex.com/color-palette/1017284
     * 00EE00
     * 008E00
     * 005F00
     * 002F00
     * 000000
     */
    /**
     * Empty theme to customize for your app.
     * See: https://developer.android.com/jetpack/compose/designsystems/custom
     */
    MaterialTheme(
        content = content,
        colors = Colors(background = Color.Black, primary = Color(0xFF90F757), primaryVariant = Color(0xFF90F757).copy(alpha = ContentAlpha. disabled), onBackground = Color.Black, )
    )
}