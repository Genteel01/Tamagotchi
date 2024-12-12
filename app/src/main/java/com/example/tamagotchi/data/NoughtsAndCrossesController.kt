package com.example.tamagotchi.data

import android.util.Log
import com.example.tamagotchi.R
import com.example.tamagotchi.presentation.GameEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.lang.Thread.sleep
import kotlin.random.Random

class NoughtsAndCrossesController(
    private val gameEngine : GameEngine
) {
    private val mutex = Mutex()

    private val mutableSquares = MutableStateFlow(
        mutableListOf(
            mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK),
            mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK),
            mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK)
        )
    )
    val squares: Flow<MutableList<MutableList<SquareStates>>> = mutableSquares

    private val mutablePlayerWin = MutableStateFlow(false)
    val playerWin: Flow<Boolean> = mutablePlayerWin

    private val mutablePetWin = MutableStateFlow(false)
    val petWin: Flow<Boolean> = mutablePetWin

    private val mutableNoWin = MutableStateFlow(false)
    val noWin: Flow<Boolean> = mutableNoWin

    fun playerMarkSquare(xPos: Int, yPos: Int) {
        if(mutableSquares.value[yPos][xPos] != SquareStates.BLANK) {
            return
        }
        mutableSquares.update {
            val newList = mutableListOf(
                mutableListOf(it[0][0], it[0][1], it[0][2]),
                mutableListOf(it[1][0], it[1][1], it[1][2]),
                mutableListOf(it[2][0], it[2][1], it[2][2])
            )
            var winConditions = checkForMatches(newList)
            var gameOver = winConditions.first || winConditions.second || !winConditions.third

            if(!gameOver) {
                newList[yPos][xPos] = SquareStates.NOUGHT
            }

            winConditions = checkForMatches(newList)
            gameOver = winConditions.first || winConditions.second || !winConditions.third
            if(!gameOver) {
                val aiCoords = chooseAiMove(newList)
                newList[aiCoords.second][aiCoords.first] = SquareStates.CROSS
                winConditions = checkForMatches(newList)
            }


            gameOver = winConditions.first || winConditions.second || !winConditions.third
            if(gameOver) {
                gameEngine.scope.launch {
                    gameEngine.playWithPet(GameState.NOUGHTS_AND_CROSSES_HAPPINESS_VALUE)
                    delay(750)
                    mutex.withLock {
                        mutablePlayerWin.update { winConditions.first }
                        mutablePetWin.update { winConditions.second }
                        mutableNoWin.update { !winConditions.third }
                    }
                }
            }

            newList
        }
    }

    private fun checkForMatches(squares : MutableList<MutableList<SquareStates>>) : Triple<Boolean, Boolean, Boolean> {
        //Check for match
        val leftColumnMatch = squares[0][0] == squares[1][0] && squares[0][0] == squares[2][0]
        val middleColumnMatch = squares[0][1] == squares[1][1] && squares[0][1] == squares[2][1]
        val rightColumnMatch = squares[0][2] == squares[1][2] && squares[0][2] == squares[2][2]

        val topRowMatch = squares[0][0] == squares[0][1] && squares[0][0] == squares[0][2]
        val middleRowMatch = squares[1][0] == squares[1][1] && squares[1][0] == squares[1][2]
        val bottomRowMatch = squares[2][0] == squares[2][1] && squares[2][0] == squares[2][2]

        val diagonalOneMatch = squares[0][0] == squares[1][1] && squares[0][0] == squares[2][2]
        val diagonalTwoMatch = squares[2][0] == squares[1][1] && squares[2][0] == squares[0][2]

        val noughtWin = ((topRowMatch || leftColumnMatch || diagonalOneMatch) && squares[0][0] == SquareStates.NOUGHT)
                || ((middleRowMatch || middleColumnMatch || diagonalTwoMatch) && squares[1][1] == SquareStates.NOUGHT)
                || ((bottomRowMatch || rightColumnMatch) && squares[2][2] == SquareStates.NOUGHT)

        val crossWin = ((topRowMatch || leftColumnMatch || diagonalOneMatch) && squares[0][0] == SquareStates.CROSS)
                || ((middleRowMatch || middleColumnMatch || diagonalTwoMatch) && squares[1][1] == SquareStates.CROSS)
                || ((bottomRowMatch || rightColumnMatch) && squares[2][2] == SquareStates.CROSS)

        var freeSquare = false
        for(row in mutableSquares.value) {
            for(square in row) {
                if(square == SquareStates.BLANK) {
                    freeSquare = true
                }
            }
        }

        return Triple(noughtWin, crossWin, freeSquare)
    }

    private fun chooseAiMove(squares : MutableList<MutableList<SquareStates>>) : Pair<Int, Int> {
        var xPosPet = Random.nextInt(3)
        var yPosPet = Random.nextInt(3)
        while(squares[yPosPet][xPosPet] != SquareStates.BLANK) {
            xPosPet = Random.nextInt(3)
            yPosPet = Random.nextInt(3)
        }

        return Pair(xPosPet, yPosPet)
    }
}

enum class SquareStates {
    BLANK,
    NOUGHT,
    CROSS
}