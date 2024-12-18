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

class RockPaperScissorsController(
    private val gameEngine : GameEngine
) {
    private val mutex = Mutex()

    private val mutableWinCondition = MutableStateFlow(MinigameStates.ONGOING)
    val winCondition: Flow<MinigameStates> = mutableWinCondition

    private val mutableAvailableForInput = MutableStateFlow(true)
    val availableForInput: Flow<Boolean> = mutableAvailableForInput

    private val mutablePlayerInput = MutableStateFlow(RockPaperScissorsMoves.NONE)
    val playerInput: Flow<RockPaperScissorsMoves> = mutablePlayerInput

    private val mutablePetInput = MutableStateFlow(RockPaperScissorsMoves.NONE)
    val petInput: Flow<RockPaperScissorsMoves> = mutablePetInput

    init {
       startIdleLoop()
    }

    fun startIdleLoop() {
        gameEngine.scope.launch {
            while(mutableAvailableForInput.value) {
                mutex.withLock {
                    mutablePetInput.update {
                        if(it == RockPaperScissorsMoves.ROCK) {
                            RockPaperScissorsMoves.PAPER
                        }
                        else if(it == RockPaperScissorsMoves.PAPER) {
                            RockPaperScissorsMoves.SCISSORS
                        }
                        else {
                            RockPaperScissorsMoves.ROCK
                        }
                    }
                }
                delay(1000)
            }
        }
    }
    fun resetGame() {
        mutableWinCondition.update { MinigameStates.ONGOING }
        mutableAvailableForInput.update { true }
        mutablePlayerInput.update { RockPaperScissorsMoves.NONE }
        mutablePetInput.update { RockPaperScissorsMoves.NONE }
        startIdleLoop()
    }
    fun playerMoved(move: RockPaperScissorsMoves) {
        gameEngine.scope.launch {
            mutex.withLock {
                mutableAvailableForInput.update { false }
                mutablePlayerInput.update { move }
                mutablePetInput.update { RockPaperScissorsMoves.NONE }
            }
            delay(750)
            val petMove = RockPaperScissorsMoves.entries[Random.nextInt(RockPaperScissorsMoves.entries.size - 1)]
            mutex.withLock {
                mutablePetInput.update { petMove }
            }
            delay(750)
            gameEngine.playWithPet(GameState.ROCK_PAPER_SCISSORS_HAPPINESS_VALUE)
            mutex.withLock {
                mutableAvailableForInput.update { true }
                val playerWins = move == RockPaperScissorsMoves.ROCK && petMove == RockPaperScissorsMoves.SCISSORS ||
                        move == RockPaperScissorsMoves.PAPER && petMove == RockPaperScissorsMoves.ROCK ||
                        move == RockPaperScissorsMoves.SCISSORS && petMove == RockPaperScissorsMoves.PAPER

                val petWins = move == RockPaperScissorsMoves.ROCK && petMove == RockPaperScissorsMoves.PAPER ||
                        move == RockPaperScissorsMoves.PAPER && petMove == RockPaperScissorsMoves.SCISSORS ||
                        move == RockPaperScissorsMoves.SCISSORS && petMove == RockPaperScissorsMoves.ROCK

                mutableWinCondition.update {
                    if(playerWins) {
                        MinigameStates.WIN
                    }
                    else if(petWins) {
                        MinigameStates.LOSS
                    }
                    else {
                        MinigameStates.DRAW
                    }
                }
            }
        }
    }
}

enum class RockPaperScissorsMoves {
    ROCK,
    PAPER,
    SCISSORS,
    NONE
}