package com.example.tamagotchi.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.PositionIndicator
import com.example.tamagotchi.R
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.Status
import com.example.tamagotchi.drivers.GameEngine

@Composable
fun StatsScreen(gameEngine: GameEngine, navigateToPlay: () -> Unit) {
    val pet = gameEngine.pet.collectAsState(initial = Pet())
    val listState = rememberScalingLazyListState()

    val status = pet.value.status
    val isIdle = status == Status.IDLE || status == Status.SLEEPING

    PositionIndicator(scalingLazyListState = listState)
    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        state = listState,

        ) {
        items(2) { i ->
            when(i) {
                0 -> {
                    val foodImages = listOf(R.drawable.food_icon_100, R.drawable.food_icon_75, R.drawable.food_icon_50, R.drawable.food_icon_25, R.drawable.food_icon_0)
                    StatsBar(onClick = {
                        gameEngine.feedPet()
                    }, stat = pet.value.food, enabled = isIdle, statImages = foodImages)
                }
                1 -> {
                    val happinessImages = listOf(R.drawable.happy_face, R.drawable.neutral_face, R.drawable.sad_face)
                    StatsBar(onClick = {
                        navigateToPlay()
                    }, stat = pet.value.happiness, enabled = isIdle, statImages = happinessImages)
                }
            }
        }
    }
}