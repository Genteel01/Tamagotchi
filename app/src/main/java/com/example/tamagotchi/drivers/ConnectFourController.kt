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
        getInitialSquareState()
    )
    val squares: Flow<MutableList<MutableList<ConnectFourSquares>>> = mutableSquares

    private val mutableWinCondition = MutableStateFlow(MinigameStates.ONGOING)
    val winCondition: Flow<MinigameStates> = mutableWinCondition

    private var finished = false

    fun getInitialSquareState(): MutableList<MutableList<ConnectFourSquares>> {
        return mutableListOf(
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
            mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        )
    }
    fun resetGame() {
        mutableWinCondition.update { MinigameStates.ONGOING }
        mutableSquares.update {
            getInitialSquareState()
        }
        finished = false
    }
    fun playerMarkSquare(column: Int) {
        if(mutableSquares.value[0][column] != ConnectFourSquares.BLANK || finished) {
            return
        }
        mutableSquares.update {
            val newList = mutableListOf(
                mutableListOf(it[0][0], it[0][1], it[0][2], it[0][3], it[0][4], it[0][5], it[0][6]),
                mutableListOf(it[1][0], it[1][1], it[1][2], it[1][3], it[1][4], it[1][5], it[1][6]),
                mutableListOf(it[2][0], it[2][1], it[2][2], it[2][3], it[2][4], it[2][5], it[2][6]),
                mutableListOf(it[3][0], it[3][1], it[3][2], it[3][3], it[3][4], it[3][5], it[3][6]),
                mutableListOf(it[4][0], it[4][1], it[4][2], it[4][3], it[4][4], it[4][5], it[4][6]),
                mutableListOf(it[5][0], it[5][1], it[5][2], it[5][3], it[5][4], it[5][5], it[5][6]),
            )
            val row = getMoveRow(newList, column)

            newList[row][column] = ConnectFourSquares.PLAYER

            var winConditions = checkForMatches(newList, row, column)
            var gameOver = winConditions.first || winConditions.second || !winConditions.third || finished
            if(!gameOver) {
                val aiColumn = chooseAiMove(newList)
                val aiRow = getMoveRow(newList, aiColumn)
                newList[aiRow][aiColumn] = ConnectFourSquares.PET
                winConditions = checkForMatches(newList, aiRow, aiColumn)
            }
            else {
                finished = true
            }


            gameOver = winConditions.first || winConditions.second || !winConditions.third || finished
            if(gameOver) {
                finished = true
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

    private fun checkForMatches(squares : MutableList<MutableList<ConnectFourSquares>>, newRow: Int, newColumn: Int) : Triple<Boolean, Boolean, Boolean> {
        //Check for match
        var playerWin = false
        var petWin = false

        //Check row
        var rowMatches = 1
        for(column in squares[newRow].indices) {
            if(column != 0) {
                val matchesPrevious = squares[newRow][column] == squares[newRow][column - 1]
                val notBlank = squares[newRow][column] != ConnectFourSquares.BLANK
                if(matchesPrevious && notBlank) {
                    rowMatches++
                }
                else {
                    rowMatches = 1
                }
                if(rowMatches >= 4) {
                    break
                }
            }
        }
        //Check column
        var columnMatches = 1
        for(row in squares.indices) {
            if(row != 0) {
                val matchesPrevious = squares[row][newColumn] == squares[row - 1][newColumn]
                val notBlank = squares[row][newColumn] != ConnectFourSquares.BLANK
                if(matchesPrevious && notBlank) {
                    columnMatches++
                }
                else {
                    columnMatches = 1
                }
                if(columnMatches >= 4) {
                    break
                }
            }
        }

        //Top left to bottom right
        var diagonalOneMatches = 1
        var diagonalOneStartRow = newRow
        var diagonalOneStartCol = newColumn

        while(diagonalOneStartRow > 0 && diagonalOneStartCol > 0) {
            diagonalOneStartRow--
            diagonalOneStartCol--
        }
        diagonalOneStartRow++
        diagonalOneStartCol++

        while(diagonalOneStartRow < squares.size && diagonalOneStartCol < squares[0].size) {
            val matchesPrevious = squares[diagonalOneStartRow][diagonalOneStartCol] == squares[diagonalOneStartRow - 1][diagonalOneStartCol - 1]
            val notBlank = squares[diagonalOneStartRow][diagonalOneStartCol] != ConnectFourSquares.BLANK
            if(matchesPrevious && notBlank) {
                diagonalOneMatches++
            }
            else {
                diagonalOneMatches = 1
            }
            if(diagonalOneMatches >= 4) {
                break
            }
            diagonalOneStartRow++
            diagonalOneStartCol++
        }

        //Top right to bottom left
        var diagonalTwoMatches = 1
        var diagonalTwoStartRow = newRow
        var diagonalTwoStartCol = newColumn

        while(diagonalTwoStartRow < squares.size - 1 && diagonalTwoStartCol > 0) {
            diagonalTwoStartRow++
            diagonalTwoStartCol--
        }
        diagonalTwoStartRow--
        diagonalTwoStartCol++

        while(diagonalTwoStartRow > 0 && diagonalTwoStartCol < squares[0].size) {
            val matchesPrevious = squares[diagonalTwoStartRow][diagonalTwoStartCol] == squares[diagonalTwoStartRow + 1][diagonalTwoStartCol - 1]
            val notBlank = squares[diagonalTwoStartRow][diagonalTwoStartCol] != ConnectFourSquares.BLANK
            if(matchesPrevious && notBlank) {
                diagonalTwoMatches++
            }
            else {
                diagonalTwoMatches = 1
            }
            if(diagonalTwoMatches >= 4) {
                break
            }
            diagonalTwoStartRow--
            diagonalTwoStartCol++
        }

        val gameOver = rowMatches >= 4 || columnMatches >= 4 || diagonalOneMatches >= 4 || diagonalTwoMatches >= 4
        playerWin = gameOver && squares[newRow][newColumn] == ConnectFourSquares.PLAYER
        petWin = gameOver && squares[newRow][newColumn] == ConnectFourSquares.PET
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
        var column = Random.nextInt(squares[0].size)
        while(squares[0][column] != ConnectFourSquares.BLANK) {
            column = Random.nextInt(squares[0].size)
        }

        return column
    }

    private fun getMoveRow(squares : MutableList<MutableList<ConnectFourSquares>>, column: Int) : Int {
        for(i in squares.size - 1 downTo 0) {
            if(squares[i][column] == ConnectFourSquares.BLANK) {
                return i
            }
        }
        return 0
    }
}

enum class ConnectFourSquares {
    BLANK,
    PLAYER,
    PET
}