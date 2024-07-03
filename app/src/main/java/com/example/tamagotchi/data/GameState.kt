package com.example.tamagotchi.data

import com.example.tamagotchi.R

class GameState() {
    var isFeeding: Boolean = false
    var foodIcon = R.drawable.food_icon_100
    var needIcon: Int? = null

    fun copy(newIsFeeding: Boolean = isFeeding, newFoodIcon: Int = foodIcon, newNeedIcon: Int? = needIcon):GameState {
        val newState = GameState()
        newState.isFeeding = newIsFeeding
        newState.foodIcon = newFoodIcon
        newState.needIcon = newNeedIcon
        return newState
    }

    companion object {
        const val FOOD_NEED : Int = 1

        val NEED_ICON_MAP : Map<Int, Int> = mapOf(FOOD_NEED to R.drawable.food_icon_100)
    }
}