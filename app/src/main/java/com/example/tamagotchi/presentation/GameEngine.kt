package com.example.tamagotchi.presentation

import androidx.compose.ui.unit.dp
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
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

    private val mutableGameState = MutableStateFlow(
        GameState()
    )

    val gameState: Flow<GameState> = mutableGameState

    init {
        scope.launch {
            while(true) {
                delay(1000)
                mutex.withLock {
                    changeFood(-0.5f)
                }
            }
        }
    }
    private fun getNewFood(currentFood: Float, changeBy: Float): Float {
        var newFood = currentFood + changeBy
        if(newFood < 0F) {
            newFood = 0F
        }
        if(newFood > Pet.MAX_FOOD) {
            newFood = Pet.MAX_FOOD
        }
        return newFood
    }

    private fun changeFood(changeBy: Float) {
        mutablePet.update {
            val newFood = getNewFood(it.food, changeBy)
            it.copy(
                newFood = newFood
            )
        }
    }

    private fun changeFeeding(status: Boolean, iconResource: Int) {
        mutableGameState.update {
            it.copy(
                newIsFeeding = status,
                newFoodIcon = iconResource
            )
        }
    }

    fun feedPet() {
        changeFeeding(true, R.drawable.food_icon_100)
        scope.launch {
            delay(500)
            mutex.withLock {
                changeFood(0.5f)
                changeFeeding(true, R.drawable.food_icon_75)
            }
            delay(500)
            mutex.withLock {
                changeFood(0.5f)
                changeFeeding(true, R.drawable.food_icon_50)
            }
            delay(500)
            mutex.withLock {
                changeFood(0.5f)
                changeFeeding(true, R.drawable.food_icon_25)
            }
            delay(500)
            mutex.withLock {
                changeFood(0.5f)
                changeFeeding(true, R.drawable.food_icon_0)
            }
            delay(500)
            mutex.withLock {
                changeFeeding(false, R.drawable.food_icon_100)
            }
        }
    }

}