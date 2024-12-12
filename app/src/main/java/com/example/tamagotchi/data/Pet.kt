package com.example.tamagotchi.data

import java.time.LocalTime

class Pet(size: Float) {
    var food : Float = MAX_STATS
    var happiness : Float = MAX_STATS
    var petSize : Float = size
    var status : Status = Status.IDLE

    companion object {
        const val MAX_STATS : Float = 10F
        const val FOOD_THRESHOLD : Float = MAX_STATS * 0.25f
        const val FOOD_CHANGE_PER_TICK = -0.5f
        const val SLEEP_FOOD_DIFFERENCE = 0.5f
        const val HAPPINESS_THRESHOLD : Float = MAX_STATS * 0.25f
        const val HAPPINESS_CHANGE_PER_TICK = -0.25f
        const val SLEEP_HAPPINESS_DIFFERENCE = 0f

        val SLEEP_START_TIME: LocalTime = LocalTime.of(21, 0)
        val SLEEP_END_TIME: LocalTime = LocalTime.of(6, 0)
    }

    fun copy(newFood: Float = food, newSize: Float = petSize, newStatus: Status = status, newHappiness: Float = happiness):Pet {
        val newPet = Pet(
            size = newSize
        )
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