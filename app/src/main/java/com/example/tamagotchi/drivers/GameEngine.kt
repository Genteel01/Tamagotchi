package com.example.tamagotchi.drivers

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.Needs
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalTime
import kotlin.math.max

class GameEngine(
    val scope: CoroutineScope
) {
    private val mutex = Mutex()
    private val mutablePet = MutableStateFlow(
        Pet()
    )
    val pet: Flow<Pet> = mutablePet

    private val mutableGameState = MutableStateFlow(
        GameState()
    )

    val gameState: Flow<GameState> = mutableGameState

    private var currentNeeds: MutableList<Needs> = mutableListOf()

    private var loop : Job? = null
    private fun addNeed(need: Needs) {
        if(!currentNeeds.contains(need)) {
            currentNeeds.add(need)
            currentNeeds.sort()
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

    fun stopLoop() {
        loop?.cancel()
    }

    fun startLoop() {
        loop = scope.launch {
            while(true) {
                delay(GameState.TICK_LENGTH)
                mutex.withLock {
                    val currentTime = LocalTime.now()
                    val isNight = currentTime.isAfter(Pet.SLEEP_START_TIME) || currentTime.isBefore(Pet.SLEEP_END_TIME)
                    val foodChange = Pet.FOOD_CHANGE_PER_TICK
                    var needsFood = false

                    val happinessChange = Pet.HAPPINESS_CHANGE_PER_TICK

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
                changeFood(1.5f)
                changeFoodIcon(R.drawable.food_icon_75)
            }
            delay(500)
            mutex.withLock {
                changeFood(1.5f)
                changeFoodIcon(R.drawable.food_icon_50)
            }
            delay(500)
            mutex.withLock {
                changeFood(1.5f)
                changeFoodIcon(R.drawable.food_icon_25)
            }
            delay(500)
            mutex.withLock {
                needsFood = changeFood(1.5f)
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

    fun saveData(dataStore: DataStore<Preferences>) : Pair<Long, Long> {
        scope.launch {
            val pet = mutablePet.value
            dataStore.edit { data ->
                data[Pet.FOOD_KEY] = pet.food
                data[Pet.HAPPINESS_KEY] = pet.happiness
                data[Pet.TIMESTAMP_KEY] = Instant.now().toEpochMilli()
            }
        }
        val food = mutablePet.value.food
        val happiness = mutablePet.value.happiness
        var ticksTilHungry = 1f
        if(food >  Pet.FOOD_THRESHOLD) {
            ticksTilHungry = (food - Pet.FOOD_THRESHOLD) / Pet.FOOD_CHANGE_PER_TICK
        }

        var ticksTilBored = 1f
        if(happiness >  Pet.HAPPINESS_THRESHOLD) {
            ticksTilBored = (happiness - Pet.HAPPINESS_THRESHOLD) / Pet.HAPPINESS_CHANGE_PER_TICK
        }

        ticksTilHungry = max(ticksTilHungry, 1f)
        ticksTilBored = max(ticksTilBored, 1f)
        return Pair((ticksTilHungry * GameState.TICK_LENGTH).toLong(), (ticksTilBored * GameState.TICK_LENGTH).toLong())
    }

    fun loadData(dataStore: DataStore<Preferences>) {
        scope.launch {
            var newFood = Pet.MAX_STATS
            var newHappiness = Pet.MAX_STATS
            var saveTime = Instant.now().toEpochMilli()
            dataStore.data.take(1).collect { data ->
                newFood = data[Pet.FOOD_KEY] ?: Pet.MAX_STATS
                newHappiness = data[Pet.HAPPINESS_KEY] ?: Pet.MAX_STATS
                saveTime = data[Pet.TIMESTAMP_KEY] ?: saveTime
            }
            val currentTime = Instant.now().toEpochMilli()
            val timeDifference = currentTime - saveTime
            val ticks = timeDifference.toFloat() / GameState.TICK_LENGTH

            newFood = getNewStat(newFood, Pet.FOOD_CHANGE_PER_TICK * ticks)
            newHappiness = getNewStat(newHappiness, Pet.HAPPINESS_CHANGE_PER_TICK * ticks)
            mutablePet.update {
                it.copy(newFood = newFood, newHappiness = newHappiness)
            }
        }
    }
}