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
        val NEED_ICON_LIST : IntList = intListOf(R.drawable.food_icon_100, R.drawable.sad_face)

        const val NOUGHTS_AND_CROSSES_HAPPINESS_VALUE = 2f
        const val ROCK_PAPER_SCISSORS_HAPPINESS_VALUE = 0.5f
        const val CONNECT_FOUR_HAPPINESS_VALUE = 3f

        const val DRAW_HAPPINESS_FACTOR = 0.75f
        const val PET_LOSS_HAPPINESS_FACTOR = 0.5f

        const val TICK_LENGTH : Long = 60*60*1000 //1 hour
    }
}

enum class Needs {
    FOOD,
    HAPPINESS
}

enum class MinigameStates {
    WIN,
    LOSS,
    DRAW,
    ONGOING
}