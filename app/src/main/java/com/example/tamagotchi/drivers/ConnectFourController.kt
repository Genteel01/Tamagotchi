package com.example.tamagotchi.drivers

import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.MinigameStates
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

class ConnectFourController(
    private val gameEngine : GameEngine
) {
    private val mutex = Mutex()

    private val mutableSquares = MutableStateFlow(
        mutableListOf(
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        )
    )
    val squares: Flow<MutableList<MutableList<ConnectFourSquares>>> = mutableSquares

    private val mutableWinCondition = MutableStateFlow(MinigameStates.ONGOING)
    val winCondition: Flow<MinigameStates> = mutableWinCondition

    fun resetGame() {
        mutableWinCondition.update { MinigameStates.ONGOING }
        mutableSquares.update {
            mutableListOf(
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
                mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            )
        }
    }
    fun playerMarkSquare(column: Int) {
        if(mutableSquares.value[0][column] != ConnectFourSquares.BLANK) {
            return
        }
        mutableSquares.update {
            val newList = mutableListOf(
                mutableListOf(it[0][0], it[0][1], it[0][2], it[0][3], it[0][4], it[0][5]),
                mutableListOf(it[1][0], it[1][1], it[1][2], it[1][3], it[1][4], it[1][5]),
                mutableListOf(it[2][0], it[2][1], it[2][2], it[2][3], it[2][4], it[2][5]),
                mutableListOf(it[3][0], it[3][1], it[3][2], it[3][3], it[3][4], it[3][5]),
                mutableListOf(it[4][0], it[4][1], it[4][2], it[4][3], it[4][4], it[4][5]),
                mutableListOf(it[5][0], it[5][1], it[5][2], it[5][3], it[5][4], it[5][5]),
            )
            var winConditions = checkForMatches(newList)
            var gameOver = winConditions.first || winConditions.second || !winConditions.third

            if(!gameOver) {
                val row = getMoveRow(newList, column)
                newList[row][column] = ConnectFourSquares.PLAYER
            }

            winConditions = checkForMatches(newList)
            gameOver = winConditions.first || winConditions.second || !winConditions.third
            if(!gameOver) {
                val aiColumn = chooseAiMove(newList)
                val aiRow = getMoveRow(newList, aiColumn)
                newList[aiRow][aiColumn] = ConnectFourSquares.PET
                winConditions = checkForMatches(newList)
            }


            gameOver = winConditions.first || winConditions.second || !winConditions.third
            if(gameOver) {
                gameEngine.scope.launch {
                    gameEngine.playWithPet(GameState.CONNECT_FOUR_HAPPINESS_VALUE)
                    delay(750)
                    mutex.withLock {
                        mutableWinCondition.update {
                            if(winConditions.first) {
                                MinigameStates.WIN
                            }
                            else if(winConditions.second) {
                                MinigameStates.LOSS
                            }
                            else {
                                MinigameStates.DRAW
                            }
                        }
                    }
                }
            }

            newList
        }
    }

    private fun checkForMatches(squares : MutableList<MutableList<ConnectFourSquares>>) : Triple<Boolean, Boolean, Boolean> {
        //Check for match
        val playerWin = false
        val petWin = false

        var freeSquare = false
        for(row in squares) {
            for(square in row) {
                if(square == ConnectFourSquares.BLANK) {
                    freeSquare = true
                }
            }
        }

        return Triple(playerWin, petWin, freeSquare)
    }

    private fun chooseAiMove(squares : MutableList<MutableList<ConnectFourSquares>>) : Int {
        var column = Random.nextInt(6)
        while(squares[0][column] != ConnectFourSquares.BLANK) {
            column = Random.nextInt(6)
        }

        return column
    }

    private fun getMoveRow(squares : MutableList<MutableList<ConnectFourSquares>>, column: Int) : Int {
        if(squares[5][column] == ConnectFourSquares.BLANK) {
            return 5
        }
        if(squares[4][column] == ConnectFourSquares.BLANK) {
            return 4
        }
        if(squares[3][column] == ConnectFourSquares.BLANK) {
            return 3
        }
        if(squares[2][column] == ConnectFourSquares.BLANK) {
            return 2
        }
        if(squares[1][column] == ConnectFourSquares.BLANK) {
            return 1
        }
        return 0
    }
}

enum class ConnectFourSquares {
    BLANK,
    PLAYER,
    PET
}