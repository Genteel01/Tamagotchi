package com.example.tamagotchi.data

import androidx.compose.ui.unit.Dp

class Pet(size: Dp) {
    var food : Float = MAX_FOOD
    var petSize : Dp = size

    companion object {
        const val MAX_FOOD : Float = 10F
    }

    fun copy(newFood: Float = food, newSize: Dp = petSize):Pet {
        val newPet = Pet(
            size = newSize
        )
        newPet.food = newFood
        return newPet
    }
}