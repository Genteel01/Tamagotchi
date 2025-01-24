package com.example.tamagotchi.data

import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import java.time.LocalTime

class Pet() {
    var food : Float = MAX_STATS
    var happiness : Float = MAX_STATS
    var status : Status = Status.IDLE

    companion object {
        const val PET_SIZE = 0.3f
        const val MAX_STATS : Float = 10F
        const val FOOD_THRESHOLD : Float = MAX_STATS * 0.25f
        const val FOOD_CHANGE_PER_TICK = -0.5f
        //const val SLEEP_FOOD_DIFFERENCE = 0.5f
        const val HAPPINESS_THRESHOLD : Float = MAX_STATS * 0.25f
        const val HAPPINESS_CHANGE_PER_TICK = -0.25f
        //const val SLEEP_HAPPINESS_DIFFERENCE = 0.1f

        val FOOD_KEY = floatPreferencesKey("food_stat")
        val HAPPINESS_KEY = floatPreferencesKey("happiness_stat")
        val TIMESTAMP_KEY = longPreferencesKey("stat_timestamp")

        val SLEEP_START_TIME: LocalTime = LocalTime.of(21, 0)
        val SLEEP_END_TIME: LocalTime = LocalTime.of(6, 0)
    }

    fun copy(newFood: Float = food, newStatus: Status = status, newHappiness: Float = happiness):Pet {
        val newPet = Pet()
        newPet.food = newFood
        newPet.status = newStatus
        newPet.happiness = newHappiness
        return newPet
    }
}

enum class Status {
    IDLE,
    SLEEPING,
    FEEDING
}