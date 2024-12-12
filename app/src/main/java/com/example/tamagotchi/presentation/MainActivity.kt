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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Text
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.compose.navigation.composable
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.NoughtsAndCrossesController
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.Status
import com.example.tamagotchi.presentation.theme.TamagotchiTheme
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder
import com.example.tamagotchi.presentation.theme.myOutlinedButtonColours


class MainActivity : ComponentActivity() {

    private var gameEngine = GameEngine(scope = lifecycleScope)
    private lateinit var navController: NavHostController
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            TamagotchiTheme {
                Box(Modifier.fillMaxSize()) {
                    SetupNavigation()
                    Overlay(modifier = Modifier.fillMaxSize().align(Alignment.Center))
                }
            }
        }

    }


    @Composable
    fun SetupNavigation() {
        navController = rememberSwipeDismissableNavController()

        val navigateToPlay = {
            navController.navigate("noughts_and_crosses_screen")
        }
        SwipeDismissableNavHost(
            navController = navController,
            startDestination = "game_screen"
        ) {
            composable("game_screen") {
                WearApp(gameEngine, navigateToStats = {
                    navController.navigate("stats_screen")
                },
                navigateToPlay = navigateToPlay)
            }
            composable("stats_screen") {
                StatsScreen(gameEngine, navigateToPlay = navigateToPlay)
            }
            composable("noughts_and_crosses_screen") {
                NoughtsAndCrossesScreen(NoughtsAndCrossesController(gameEngine))
            }

        }
    }
}


@Composable
fun WearApp(gameEngine: GameEngine, navigateToStats: () -> Unit, navigateToPlay: () -> Unit) {

    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 0.3f))
    val imageSize = (pet.value.petSize * radius).dp

    val status = pet.value.status
    val isFeeding = status == Status.FEEDING
    val isIdle = status == Status.IDLE || status == Status.SLEEPING
    val isSleeping = status == Status.SLEEPING

    val gameState = gameEngine.gameState.collectAsState(initial = GameState())
    val feedImage = gameState.value.foodIcon
    val petNeedIcon = gameState.value.needIcon
    var foodButtonTint = MaterialTheme.colors.primary

    val petIcon = if(isSleeping) {
        R.drawable.sleeping_fox
    } else {
        R.drawable.fox
    }
    if(isFeeding) {
        foodButtonTint = MaterialTheme.colors.primaryVariant
    }

    var foodImage = R.drawable.food_icon_100
    val food = pet.value.food
    if (food == 0f) {
        foodImage = R.drawable.food_icon_0
    } else if (food <= Pet.MAX_STATS * 0.25) {
        foodImage = R.drawable.food_icon_25
    } else if (food <= Pet.MAX_STATS * 0.5) {
        foodImage = R.drawable.food_icon_50
    } else if (food <= Pet.MAX_STATS * 0.75) {
        foodImage = R.drawable.food_icon_75
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val (foodButton, statsButton, character, foodIcon, needIcon, speechIcon, sleepText, playButton) = createRefs()

        Image(painter = painterResource(id = petIcon),
            contentDescription = "Splash Icon",
            colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
            modifier = Modifier
                .size(imageSize)
                .constrainAs(character) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                }
        )
        if(isSleeping) {
            Text(text = " Z\n" +
                    "  Z\n" +
                    "Z",
                color = MaterialTheme.colors.primary,
                modifier = Modifier
                    .constrainAs(sleepText) {
                        start.linkTo(character.end, margin = 8.dp)
                        bottom.linkTo(character.bottom, margin = imageSize * 0.6f)
                        top.linkTo(character.top)
                    }
                    .width((radius * 0.3f).dp)
                    )
        }

        OutlinedCompactButton(
            onClick = {
                gameEngine.feedPet()
            },
            enabled = isIdle,
            colors = myOutlinedButtonColours(),
            modifier = Modifier.constrainAs(foodButton) {
                end.linkTo(parent.end, margin = 4.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            },
            border = myOutlinedButtonBorder()
        ) {
            Image(
                painter = painterResource(id = foodImage),
                colorFilter = ColorFilter.tint(foodButtonTint),
                contentDescription = "Splash Icon",
                modifier = Modifier.padding(6.dp)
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
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                contentDescription = "Splash Icon",
                modifier = Modifier.padding(6.dp)
            )
        }
        OutlinedCompactButton(
            onClick = {
                navigateToPlay()
            },
            enabled = isIdle,
            modifier = Modifier.constrainAs(playButton) {
                start.linkTo(statsButton.end)
                bottom.linkTo(statsButton.bottom, margin = 12.dp)
            },
            border = myOutlinedButtonBorder()
        ) {
            Image(
                painter = painterResource(id = R.drawable.baseline_play_arrow_24),
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                contentDescription = "Splash Icon",
                modifier = Modifier.padding(6.dp)
            )
        }
        if(isFeeding) {
            Image(painter = painterResource(id = feedImage),
                contentDescription = "Splash Icon",
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                modifier = Modifier
                    .constrainAs(foodIcon) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .width((radius * 0.25f).dp)
                    .height((radius * 0.25f).dp)
            )
        }
        if(petNeedIcon != null) {
            Image(painter = painterResource(id = R.drawable.speech_bubble),
                contentDescription = "Splash Icon",
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                modifier = Modifier
                    .constrainAs(speechIcon) {
                        end.linkTo(character.start, margin = 8.dp)
                        bottom.linkTo(character.bottom, margin = imageSize * 0.6f)
                        top.linkTo(character.top)
                    }
                    .width((radius * 0.25f).dp)
                    .height((radius * 0.25f).dp)
            )
            Image(painter = painterResource(id = R.drawable.food_icon_100),
                contentDescription = "Splash Icon",
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                modifier = Modifier
                    .constrainAs(needIcon) {
                        start.linkTo(speechIcon.start)
                        end.linkTo(speechIcon.end)
                        bottom.linkTo(speechIcon.bottom, margin = (radius * 0.04f).dp)
                        top.linkTo(speechIcon.top)
                    }
                    .width((radius * 0.14f).dp)
                    .height((radius * 0.14f).dp)
            )
        }
    }
}

@Composable
fun StatsScreen(gameEngine: GameEngine, navigateToPlay: () -> Unit) {
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 0.3f))
    val listState = rememberScalingLazyListState()

    val status = pet.value.status
    val isIdle = status == Status.IDLE || status == Status.SLEEPING

    PositionIndicator(scalingLazyListState = listState)
    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        state = listState,

    ) {
        items(2) { i ->
            when(i) {
                0 -> {
                    val foodImages = listOf(R.drawable.food_icon_100, R.drawable.food_icon_75, R.drawable.food_icon_50, R.drawable.food_icon_25, R.drawable.food_icon_0)
                    StatsBar(onClick = {
                        gameEngine.feedPet()
                    }, stat = pet.value.food, enabled = isIdle, statImages = foodImages)
                }
                1 -> {
                    val happinessImages = listOf(R.drawable.baseline_circle_outline_24, R.drawable.baseline_play_arrow_24, R.drawable.baseline_close_24)
                    StatsBar(onClick = {
                        navigateToPlay()
                    }, stat = pet.value.happiness, enabled = isIdle, statImages = happinessImages)
                }
            }
        }
    }
}