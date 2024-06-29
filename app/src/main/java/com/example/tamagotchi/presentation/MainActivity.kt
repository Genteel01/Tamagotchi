/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.example.tamagotchi.presentation

import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Text
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.compose.navigation.composable
import com.example.tamagotchi.R
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.TamagotchiTheme


class MainActivity : ComponentActivity() {

    private var gameEngine = GameEngine(scope = lifecycleScope)
    private lateinit var navController: NavHostController
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            TamagotchiTheme {
                SetupNavigation()
            }
        }

    }


    @Composable
    fun SetupNavigation() {
        navController = rememberSwipeDismissableNavController()
        SwipeDismissableNavHost(
            navController = navController,
            startDestination = "game_screen"
        ) {
            composable("game_screen") {
                WearApp(gameEngine, navigateToStats = {
                    navController.navigate("stats_screen")
                })
            }
            composable("stats_screen") {
                StatsScreen(gameEngine)
            }

        }
    }
}


@Composable
fun WearApp(gameEngine: GameEngine, navigateToStats: () -> Unit) {
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 40.dp))
    val imageSize = pet.value.petSize + (pet.value.petSize * (pet.value.food / Pet.MAX_FOOD))
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val (foodButton, statsButton, character) = createRefs()

            Image(painter = painterResource(id = R.drawable.drawing),
                contentDescription = "Splash Icon",
                Modifier
                    .size(imageSize)
                    .constrainAs(character) {
                        start.linkTo(parent.start, margin = 16.dp)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
            OutlinedCompactButton(
                onClick = {
                    gameEngine.changeFood(1f)
                },
                Modifier.constrainAs(foodButton) {
                    end.linkTo(parent.end, margin = 4.dp)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                },
                border = ButtonDefaults.outlinedButtonBorder(
                    borderColor = MaterialTheme.colors.primaryVariant,
                    borderWidth = 1.5.dp
                )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.food_icon_100),
                    contentDescription = "Splash Icon",
                    Modifier.padding(6.dp)
                )
            }
            OutlinedCompactButton(
                onClick = {
                    navigateToStats()
                          },
                Modifier.constrainAs(statsButton) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom, margin = 4.dp)
                },
                border = ButtonDefaults.outlinedButtonBorder(
                    borderColor = MaterialTheme.colors.primaryVariant,
                    borderWidth = 1.5.dp
                )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_query_stats_24),
                    contentDescription = "Splash Icon",
                    Modifier.padding(6.dp)
                )
            }
        }
}

@Composable
fun StatsScreen(gameEngine: GameEngine) {
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 40.dp))
    val listState = rememberScalingLazyListState()
    PositionIndicator(scalingLazyListState = listState)
    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        state = listState
    ) {
        item {
            FoodBar(onClick = {
                gameEngine.changeFood(1f)
            }, food = pet.value.food)
        }
    }
}