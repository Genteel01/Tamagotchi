package com.example.tamagotchi.presentation

import android.util.Log
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GameEngine(
    private val scope: CoroutineScope
) {
    val mutex = Mutex()
    private val mutableImageSize = MutableStateFlow(
        40.dp
    )
    val imageSize: Flow<Dp> = mutableImageSize

    init {
        scope.launch {
            while(true) {
                delay(1000)
                mutex.withLock {
                    mutableImageSize.update {
                        it + 1.dp
                    }
                }
                Log.d("LOGGING", "In Coroutine")
            }
        }
    }
}