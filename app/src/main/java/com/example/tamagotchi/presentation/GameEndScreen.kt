package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.data.MinigameStates
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder

@Composable
fun GameEndScreen(state: MinigameStates, modifier: Modifier = Modifier, restartBehaviour: (() -> Unit)? = null) {
    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)


    ConstraintLayout(
        modifier = modifier
    ) {
        val (finishText, character, speechIcon, needIcon, restartButton) = createRefs()

        if(state != MinigameStates.ONGOING) {
            var text = stringResource(id = R.string.game_draw_text)
            var faceIcon = R.drawable.neutral_face
            if(state == MinigameStates.WIN) {
                faceIcon = R.drawable.sad_face
                text = stringResource(id = R.string.game_win_text)
            } else if(state == MinigameStates.LOSS) {
                faceIcon = R.drawable.happy_face
                text = stringResource(id = R.string.game_lose_text)
            }
            val imageSize = (Pet.PET_SIZE * radius).dp
            Image(painter = painterResource(id = R.drawable.fox),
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
            Image(painter = painterResource(id = faceIcon),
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
            Text(text = text, color = MaterialTheme.colors.primary,
                modifier = Modifier.constrainAs(finishText) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(character.top)
                })

            if(restartBehaviour != null) {
                //Restart button
                OutlinedCompactButton(
                    onClick = {
                        restartBehaviour()
                    },
                    modifier = Modifier.constrainAs(restartButton) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                        top.linkTo(character.bottom)
                    },
                    border = myOutlinedButtonBorder()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.baseline_replay_24),
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                        contentDescription = "",
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        }
    }

}