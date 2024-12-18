package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import com.example.tamagotchi.R
import com.example.tamagotchi.data.MinigameStates
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.drivers.RockPaperScissorsController
import com.example.tamagotchi.drivers.RockPaperScissorsMoves
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder

@Composable
fun RockPaperScissorsScreen(controller: RockPaperScissorsController) {
    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)

    val imageSize = (Pet.PET_SIZE * radius).dp

    val winCondition = controller.winCondition.collectAsState(initial = MinigameStates.ONGOING)
    
    val inputEnabled = controller.availableForInput.collectAsState(initial = true)

    val playerInput = controller.playerInput.collectAsState(initial = RockPaperScissorsMoves.NONE)
    val petInput = controller.petInput.collectAsState(initial = RockPaperScissorsMoves.NONE)

    val playerImage = if(playerInput.value == RockPaperScissorsMoves.ROCK) {
        R.drawable.rock
    } else if(playerInput.value == RockPaperScissorsMoves.PAPER) {
        R.drawable.paper
    } else if(playerInput.value == RockPaperScissorsMoves.SCISSORS) {
        R.drawable.baseline_content_cut_24
    } else {
        R.drawable.blank_image
    }

    val petImage = if(petInput.value == RockPaperScissorsMoves.ROCK) {
        R.drawable.rock
    } else if(petInput.value == RockPaperScissorsMoves.PAPER) {
        R.drawable.paper
    } else if(petInput.value == RockPaperScissorsMoves.SCISSORS) {
        R.drawable.baseline_content_cut_24
    } else {
        R.drawable.blank_image
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val (rockButton, paperButton, scissorsButton, petMove, playerMove) = createRefs()
        val (endScreen) = createRefs()

        GameEndScreen(state = winCondition.value, modifier = Modifier
            .fillMaxSize()
            .constrainAs(endScreen) {
                start.linkTo(parent.start)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                end.linkTo(parent.end)
            }, restartBehaviour = {controller.resetGame()})
        if(winCondition.value == MinigameStates.ONGOING) {
            //Paper Button
            OutlinedCompactButton(
                onClick = {
                    controller.playerMoved(RockPaperScissorsMoves.PAPER)
                },
                enabled = inputEnabled.value,
                modifier = Modifier.constrainAs(paperButton) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom, margin = 4.dp)
                },
                border = myOutlinedButtonBorder()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.paper),
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    contentDescription = "",
                    modifier = Modifier.padding(6.dp)
                )
            }
            //Scissors Button
            OutlinedCompactButton(
                onClick = {
                    controller.playerMoved(RockPaperScissorsMoves.SCISSORS)
                },
                enabled = inputEnabled.value,
                modifier = Modifier.constrainAs(scissorsButton) {
                    start.linkTo(paperButton.end)
                    bottom.linkTo(paperButton.bottom, margin = 12.dp)
                },
                border = myOutlinedButtonBorder()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_content_cut_24),
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    contentDescription = "",
                    modifier = Modifier.padding(6.dp)
                )
            }
            //Rock Button
            OutlinedCompactButton(
                onClick = {
                    controller.playerMoved(RockPaperScissorsMoves.ROCK)
                },
                enabled = inputEnabled.value,
                modifier = Modifier.constrainAs(rockButton) {
                    end.linkTo(paperButton.start)
                    bottom.linkTo(paperButton.bottom, margin = 12.dp)
                },
                border = myOutlinedButtonBorder()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.rock),
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    contentDescription = "",
                    modifier = Modifier.padding(6.dp)
                )
            }
            //Player Image
            Image(painter = painterResource(id = playerImage),
                contentDescription = "",
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                modifier = Modifier
                    .size(imageSize)
                    .constrainAs(playerMove) {
                        start.linkTo(parent.start)
                        end.linkTo(petMove.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
            //Pet Image
            Image(painter = painterResource(id = petImage),
                contentDescription = "",
                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                modifier = Modifier
                    .size(imageSize)
                    .constrainAs(petMove) {
                        start.linkTo(playerMove.end)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
        }
    }

}