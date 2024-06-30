/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.example.tamagotchi.presentation

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.compose.navigation.composable
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.TamagotchiTheme
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder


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

    val gameState = gameEngine.gameState.collectAsState(initial = GameState())
    val feedImage = gameState.value.foodIcon
    val isFeeding = gameState.value.isFeeding

    var foodImage = R.drawable.food_icon_100
    val food = pet.value.food
    if (food == 0f) {
        foodImage = R.drawable.food_icon_0
    } else if (food <= Pet.MAX_FOOD * 0.25) {
        foodImage = R.drawable.food_icon_25
    } else if (food <= Pet.MAX_FOOD * 0.5) {
        foodImage = R.drawable.food_icon_50
    } else if (food <= Pet.MAX_FOOD * 0.75) {
        foodImage = R.drawable.food_icon_75
    }
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val (foodButton, statsButton, character, foodIcon) = createRefs()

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
                gameEngine.feedPet()
            },
            enabled = !isFeeding,
            modifier = Modifier.constrainAs(foodButton) {
                end.linkTo(parent.end, margin = 4.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            },
            border = myOutlinedButtonBorder()
        ) {
            Image(
                painter = painterResource(id = foodImage),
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
            border = myOutlinedButtonBorder()
        ) {
            Image(
                painter = painterResource(id = R.drawable.baseline_query_stats_24),
                contentDescription = "Splash Icon",
                Modifier.padding(6.dp)
            )
        }
        if(isFeeding) {
            Image(painter = painterResource(id = feedImage),
                contentDescription = "Splash Icon",
                Modifier
                    .constrainAs(foodIcon) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .width(32.dp)
                    .height(32.dp)
            )
        }
    }
}

@Composable
fun StatsScreen(gameEngine: GameEngine) {
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 40.dp))
    val listState = rememberScalingLazyListState()

    val gameState = gameEngine.gameState.collectAsState(initial = GameState())
    val isFeeding = gameState.value.isFeeding
    PositionIndicator(scalingLazyListState = listState)
    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        state = listState,

    ) {
        item {
            FoodBar(onClick = {
                gameEngine.feedPet()
            }, food = pet.value.food, enabled = !isFeeding)
        }
    }
}