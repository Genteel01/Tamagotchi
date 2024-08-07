package com.example.tamagotchi.data

import androidx.compose.ui.unit.Dp
import java.time.LocalTime

class Pet(size: Dp) {
    var food : Float = MAX_FOOD
    var petSize : Dp = size
    var status : Status = Status.IDLE

    companion object {
        const val MAX_FOOD : Float = 10F
        const val FOOD_THRESHOLD : Float = MAX_FOOD * 0.25f
        const val FOOD_CHANGE_PER_TICK = -0.5f
        const val SLEEP_FOOD_DIFFERENCE = 0.5f

        val SLEEP_START_TIME: LocalTime = LocalTime.of(21, 0)
        val SLEEP_END_TIME: LocalTime = LocalTime.of(6, 0)
    }

    fun copy(newFood: Float = food, newSize: Dp = petSize, newStatus: Status = status):Pet {
        val newPet = Pet(
            size = newSize
        )
        newPet.food = newFood
        newPet.status = newStatus
        return newPet
    }
}

enum class Status {
    IDLE,
    SLEEPING,
    FEEDING
}