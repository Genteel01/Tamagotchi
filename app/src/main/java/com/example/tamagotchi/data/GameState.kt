package com.example.tamagotchi.data

import com.example.tamagotchi.R

class GameState() {
    var isFeeding: Boolean = false
    var foodIcon = R.drawable.food_icon_100

    fun copy(newIsFeeding: Boolean = isFeeding, newFoodIcon: Int = foodIcon):GameState {
        val newState = GameState()
        newState.isFeeding = newIsFeeding
        newState.foodIcon = newFoodIcon
        return newState
    }
}