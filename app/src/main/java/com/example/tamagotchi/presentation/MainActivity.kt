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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.TamagotchiTheme


class MainActivity : ComponentActivity() {

    private var gameEngine = GameEngine(scope = lifecycleScope)
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()
        Log.d("Logging", "OnCreate")
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            WearApp(gameEngine)
        }

    }
}

@Composable
fun WearApp(gameEngine: GameEngine) {
    val pet = gameEngine.pet.collectAsState(initial = Pet(size = 40.dp))
    val imageSize = pet.value.petSize + (pet.value.petSize * (pet.value.food / Pet.MAX_FOOD))
    TamagotchiTheme {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
        ) {
            val (button, character) = createRefs()

            Image(painter = painterResource(id = R.drawable.drawing), contentDescription = "Splash Icon",
                Modifier
                    .size(imageSize)
                    .constrainAs(character) {
                        start.linkTo(parent.start, margin = 16.dp)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
            OutlinedCompactButton(onClick = {
                gameEngine.changeFood(1f)
                                            },
                Modifier.constrainAs(button) {
                    end.linkTo(parent.end, margin = 4.dp)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                },
                border = ButtonDefaults.outlinedButtonBorder(borderColor = MaterialTheme.colors.primaryVariant, borderWidth = 1.5.dp)) {
                Image(painter = painterResource(id = R.drawable.food_icon_100), contentDescription = "Splash Icon", Modifier.padding(6.dp))
            }
        }
    }
}

@Composable
fun Greeting(greetingName: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colors.primary,
        text = stringResource(R.string.hello_world, greetingName)
    )

}

/*@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp(40.dp)
}*/