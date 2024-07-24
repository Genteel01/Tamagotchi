package com.example.tamagotchi.presentation

import androidx.collection.MutableIntList
import androidx.collection.mutableIntListOf
import androidx.compose.ui.unit.dp
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.Needs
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

    private var currentNeeds: MutableList<Needs> = mutableListOf()

    private fun addNeed(need: Needs) {
        if(!currentNeeds.contains(need)) {
            currentNeeds.add(need)
            currentNeeds.sortDescending()
            handleNewNeedIcon()
        }
    }

    private fun removeNeed(need: Needs) {
        val removedSomething = currentNeeds.remove(need)
        if(removedSomething) {
            handleNewNeedIcon()
        }
    }

    private fun handleNewNeedIcon() {
        var needIcon: Int? = null
        if(currentNeeds.isNotEmpty()) {
            needIcon = GameState.NEED_ICON_LIST[currentNeeds[0].ordinal]
        }
        mutableGameState.update {
            it.copy(
                newNeedIcon = needIcon
            )
        }
    }

    init {
        scope.launch {
            while(true) {
                delay(1000)
                mutex.withLock {
                    val needsFood = changeFood(-0.5f)
                    if(needsFood) {
                        addNeed(Needs.FOOD)
                    }
                    else {
                        removeNeed(Needs.FOOD)
                    }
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

    private fun changeFood(changeBy: Float): Boolean {
        var needsFood = false
        mutablePet.update {
            val newFood = getNewFood(it.food, changeBy)
            if(newFood <= Pet.FOOD_THRESHOLD) {
                needsFood = true
            }
            it.copy(
                newFood = newFood
            )
        }
        return needsFood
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
        var needsFood: Boolean
        changeFeeding(true, R.drawable.food_icon_100)
        scope.launch {
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFeeding(true, R.drawable.food_icon_75)
            }
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFeeding(true, R.drawable.food_icon_50)
            }
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFeeding(true, R.drawable.food_icon_25)
            }
            delay(500)
            mutex.withLock {
                needsFood = changeFood(1f)
                changeFeeding(true, R.drawable.food_icon_0)
            }
            delay(500)
            mutex.withLock {
                if(needsFood) {
                    addNeed(Needs.FOOD)
                }
                else {
                    removeNeed(Needs.FOOD)
                }
                changeFeeding(false, R.drawable.food_icon_100)
            }
        }
    }

}