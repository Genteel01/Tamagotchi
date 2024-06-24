package com.example.tamagotchi.presentation

import android.util.Log
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.tamagotchi.data.Pet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GameEngine(
    private val scope: CoroutineScope
) {
    private val mutex = Mutex()
    private val mutablePet = MutableStateFlow(
        Pet(
            size = 80.dp
        )
    )
    val pet: Flow<Pet> = mutablePet

    init {
        scope.launch {
            while(true) {
                delay(1000)
                mutex.withLock {
                    changeFood(-0.5f)
                }
                Log.d("LOGGING", "In Coroutine")
            }
        }
    }

    fun changeFood(changeBy: Float) {
        mutablePet.update {
            var newFood = it.food + changeBy
            if(newFood < 0F) {
                newFood = 0F
            }
            if(newFood > Pet.MAX_FOOD) {
                newFood = Pet.MAX_FOOD
            }

            it.copy(
                newFood = newFood
            )
        }
    }
}