package com.example.tamagotchi.presentation

import androidx.compose.ui.unit.dp
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.Needs
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalTime

class GameEngine(
    val scope: CoroutineScope
) {
    private val mutex = Mutex()
    private val mutablePet = MutableStateFlow(
        Pet(
            size = 0.28f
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
                    val currentTime = LocalTime.now()
                    val isNight = currentTime.isAfter(Pet.SLEEP_START_TIME) || currentTime.isBefore(Pet.SLEEP_END_TIME)
                    var foodChange = Pet.FOOD_CHANGE_PER_TICK
                    if(isNight) {
                        foodChange *= Pet.SLEEP_FOOD_DIFFERENCE
                    }
                    var needsFood = false

                    var happinessChange = Pet.HAPPINESS_CHANGE_PER_TICK
                    if(isNight) {
                        happinessChange *= Pet.SLEEP_HAPPINESS_DIFFERENCE
                    }

                    var needsHappiness = false

                    mutablePet.update {
                        val newFood = getNewStat(it.food, foodChange)
                        if(newFood <= Pet.FOOD_THRESHOLD) {
                            needsFood = true
                        }

                        val newHappiness = getNewStat(it.happiness, happinessChange)
                        if(newHappiness <= Pet.HAPPINESS_THRESHOLD) {
                            needsHappiness = true
                        }

                        val newStatus = if(isNight && it.status == Status.IDLE) {
                            Status.SLEEPING
                        } else if(!isNight && it.status == Status.SLEEPING) {
                            Status.IDLE
                        }
                        else {
                            it.status
                        }
                        it.copy(
                            newFood = newFood,
                            newHappiness = newHappiness,
                            newStatus = newStatus
                        )
                    }

                    if(needsFood) {
                        addNeed(Needs.FOOD)
                    }
                    else {
                        removeNeed(Needs.FOOD)
                    }
                    if(needsHappiness) {
                        addNeed(Needs.HAPPINESS)
                    }
                    else {
                        removeNeed(Needs.HAPPINESS)
                    }
                }
            }
        }
    }
    private fun getNewStat(currentStat: Float, changeBy: Float): Float {
        var newStat = currentStat + changeBy
        if(newStat < 0F) {
            newStat = 0F
        }
        if(newStat > Pet.MAX_STATS) {
            newStat = Pet.MAX_STATS
        }
        return newStat
    }

    private fun changeFood(changeBy: Float): Boolean {
        var needsFood = false
        mutablePet.update {
            val newFood = getNewStat(it.food, changeBy)
            if(newFood <= Pet.FOOD_THRESHOLD) {
                needsFood = true
            }
            it.copy(
                newFood = newFood
            )
        }
        return needsFood
    }

    private fun changeFoodIcon(iconResource: Int) {
        mutableGameState.update {
            it.copy(
                newFoodIcon = iconResource
            )
        }
    }

    fun feedPet() {
        val oldStatus = mutablePet.value.status

        var needsFood: Boolean
        changeFoodIcon(R.drawable.food_icon_100)
        scope.launch {
            mutex.withLock {
                mutablePet.update {
                    it.copy(newStatus = Status.FEEDING)
                }
            }
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFoodIcon(R.drawable.food_icon_75)
            }
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFoodIcon(R.drawable.food_icon_50)
            }
            delay(500)
            mutex.withLock {
                changeFood(1f)
                changeFoodIcon(R.drawable.food_icon_25)
            }
            delay(500)
            mutex.withLock {
                needsFood = changeFood(1f)
                changeFoodIcon(R.drawable.food_icon_0)
            }
            delay(500)
            mutex.withLock {
                if(needsFood) {
                    addNeed(Needs.FOOD)
                }
                else {
                    removeNeed(Needs.FOOD)
                }
                changeFoodIcon(R.drawable.food_icon_100)
                mutablePet.update {
                    it.copy(newStatus = oldStatus)
                }
            }
        }
    }

    fun playWithPet(happinessChange : Float) {
        var needsHappiness = false
        mutablePet.update {
            val newHappiness = getNewStat(it.happiness, happinessChange)
            if(newHappiness <= Pet.HAPPINESS_THRESHOLD) {
                needsHappiness = true
            }
            it.copy(
                newHappiness = newHappiness
            )
        }
        if(needsHappiness) {
            addNeed(Needs.HAPPINESS)
        }
        else {
            removeNeed(Needs.HAPPINESS)
        }
    }

}