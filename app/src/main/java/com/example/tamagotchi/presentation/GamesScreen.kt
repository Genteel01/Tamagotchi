package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactChip
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.presentation.theme.myOutlinedChipBorder

@Composable
fun GamesScreen(navigateToNAC: () -> Unit, navigateToRPC: () -> Unit, navigateToCF: () -> Unit) {
    val listState = rememberScalingLazyListState()

    val imageTint = MaterialTheme.colors.primary
    PositionIndicator(scalingLazyListState = listState)
    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        state = listState,

        ) {
        items(3) { i ->
            var icon = R.drawable.baseline_play_arrow_24
            var text = stringResource(id = R.string.default_game_name)
            var click = {}
            when(i) {
                0 -> {
                    icon = R.drawable.baseline_grid_3x3_24
                    text = stringResource(id = R.string.noughts_and_crosses_name)
                    click = navigateToNAC
                }
                1 -> {
                    icon = R.drawable.baseline_content_cut_24
                    text = stringResource(R.string.rock_paper_scissors_name)
                    click = navigateToRPC
                }
                2 -> {
                    icon = R.drawable.baseline_grid_4x4_24
                    text = stringResource(R.string.connect_four_name)
                    click = navigateToCF
                }
            }
            OutlinedCompactChip(
                onClick = click,
                colors = ChipDefaults.outlinedChipColors(),
                border = myOutlinedChipBorder(),
                modifier = Modifier,
                icon = { Image(painter = painterResource(id = icon), contentDescription = "", colorFilter = ColorFilter.tint(imageTint), modifier = Modifier.padding(vertical = 6.dp)) },
                label = {
                    Text(text = text)
                }
            )
        }
    }
}