package com.example.tamagotchi.data

import androidx.collection.IntList
import androidx.collection.intListOf
import com.example.tamagotchi.R

class GameState() {
    var foodIcon = R.drawable.food_icon_100
    var needIcon: Int? = null

    fun copy(
        newFoodIcon: Int = foodIcon,
        newNeedIcon: Int? = needIcon,
    ):GameState {
        val newState = GameState()
        newState.foodIcon = newFoodIcon
        newState.needIcon = newNeedIcon
        return newState
    }

    companion object {
        val NEED_ICON_LIST : IntList = intListOf(R.drawable.food_icon_100)
    }
}

enum class Needs {
    FOOD
}