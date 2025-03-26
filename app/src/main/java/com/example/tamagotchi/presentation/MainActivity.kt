/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.example.tamagotchi.presentation

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.Text
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.compose.navigation.composable
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.drivers.NoughtsAndCrossesController
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.Status
import com.example.tamagotchi.drivers.ConnectFourController
import com.example.tamagotchi.drivers.GameEngine
import com.example.tamagotchi.drivers.NotificationSender
import com.example.tamagotchi.drivers.RockPaperScissorsController
import com.example.tamagotchi.presentation.theme.TamagotchiTheme
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder
import com.example.tamagotchi.presentation.theme.myOutlinedButtonColours
import java.util.concurrent.TimeUnit


class MainActivity : ComponentActivity() {

    private var gameEngine = GameEngine(scope = lifecycleScope)
    private lateinit var navController: NavHostController

    private val Context.dataStore by preferencesDataStore(name = "data")
    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
        }
        createNotificationChannels()
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            TamagotchiTheme {
                Box(Modifier.fillMaxSize()) {
                    SetupNavigation()
                    Overlay(modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center))
                }
            }
        }

    }

    private fun createNotificationChannels() {
        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelName = getString(R.string.notification_channel_title)
        val channelDescriptionText = getString(R.string.notification_channel_text)
        val channelImportance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(NotificationSender.NOTIFICATION_CHANNEL_ID, channelName, channelImportance).apply {
            description = channelDescriptionText
        }

        notificationManager.createNotificationChannel(channel)
    }

    override fun onPause() {
        super.onPause()
        gameEngine.stopLoop()
        val notificationDelays = gameEngine.saveData(dataStore)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            val notificationId = 0

            val foodNotificationWorkRequest: WorkRequest = OneTimeWorkRequestBuilder<NotificationSender>()
                .setInitialDelay(notificationDelays.first, TimeUnit.MILLISECONDS)
                .setInputData(inputData = workDataOf(
                    Pair(NotificationSender.NOTIFICATION_ID_KEY, notificationId),
                    Pair(NotificationSender.NOTIFICATION_TITLE_KEY, getString(R.string.food_notification_title)),
                    Pair(NotificationSender.NOTIFICATION_TEXT_KEY, getString(R.string.food_notification_text)),
                    Pair(NotificationSender.NOTIFICATION_PRIORITY_KEY, NotificationCompat.PRIORITY_DEFAULT),
                    Pair(NotificationSender.NOTIFICATION_ICON_KEY, R.drawable.food_icon_25),
                ))
                .build()

            val happinessNotificationWorkRequest: WorkRequest = OneTimeWorkRequestBuilder<NotificationSender>()
                .setInitialDelay(notificationDelays.second, TimeUnit.MILLISECONDS)
                .setInputData(inputData = workDataOf(
                    Pair(NotificationSender.NOTIFICATION_ID_KEY, notificationId),
                    Pair(NotificationSender.NOTIFICATION_TITLE_KEY, getString(R.string.happiness_notification_title)),
                    Pair(NotificationSender.NOTIFICATION_TEXT_KEY, getString(R.string.happiness_notification_title)),
                    Pair(NotificationSender.NOTIFICATION_PRIORITY_KEY, NotificationCompat.PRIORITY_DEFAULT),
                    Pair(NotificationSender.NOTIFICATION_ICON_KEY, R.drawable.sad_face),
                ))
                .build()

            WorkManager.getInstance(this).enqueue(listOf(foodNotificationWorkRequest, happinessNotificationWorkRequest))
        }

    }

    override fun onResume() {
        super.onResume()
        gameEngine.loadData(dataStore)
        //gameEngine.startLoop()
        WorkManager.getInstance(this).cancelAllWork()
    }


    @Composable
    fun SetupNavigation() {
        navController = rememberSwipeDismissableNavController()

        val navigateToPlay = {
            navController.navigate("play_screen")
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
            composable("play_screen") {
                GamesScreen(
                    navigateToNAC = { navController.navigate("noughts_and_crosses_screen") },
                    navigateToRPC = { navController.navigate("rock_paper_scissors_screen") },
                    navigateToCF = { navController.navigate("connect_four_screen") })
            }
            composable("noughts_and_crosses_screen") {
                NoughtsAndCrossesScreen(NoughtsAndCrossesController(gameEngine))
            }
            composable("rock_paper_scissors_screen") {
                RockPaperScissorsScreen(RockPaperScissorsController(gameEngine))
            }
            composable("connect_four_screen") {
                ConnectFourScreen(ConnectFourController(gameEngine))
            }

        }
    }
}


@Composable
fun WearApp(gameEngine: GameEngine, navigateToStats: () -> Unit, navigateToPlay: () -> Unit) {

    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)
    val pet = gameEngine.pet.collectAsState(initial = Pet())
    val imageSize = (Pet.PET_SIZE * radius).dp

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
            contentDescription = "",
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
                contentDescription = "",
                modifier = Modifier.padding(6.dp)
            )
        }
        //Stats button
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
                contentDescription = "",
                modifier = Modifier.padding(6.dp)
            )
        }
        //Play button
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
                contentDescription = "",
                modifier = Modifier.padding(6.dp)
            )
        }
        if(isFeeding) {
            Image(painter = painterResource(id = feedImage),
                contentDescription = "",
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
                contentDescription = "",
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
            Image(painter = painterResource(id = petNeedIcon),
                contentDescription = "",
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