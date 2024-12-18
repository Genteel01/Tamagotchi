package com.example.tamagotchi.presentation

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactButton
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.data.GameState
import com.example.tamagotchi.data.NoughtsAndCrossesController
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.data.SquareStates
import com.example.tamagotchi.data.Status
import com.example.tamagotchi.presentation.theme.myOutlinedButtonBorder
import com.example.tamagotchi.presentation.theme.myOutlinedButtonColours

@Composable
fun NoughtsAndCrossesScreen(noughtsAndCrossesController: NoughtsAndCrossesController) {
    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)

    val squares = noughtsAndCrossesController.squares.collectAsState(initial = mutableListOf(
        mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK),
        mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK),
        mutableListOf(SquareStates.BLANK, SquareStates.BLANK, SquareStates.BLANK)
    ))

    val playerWin = noughtsAndCrossesController.playerWin.collectAsState(initial = false)
    val petWin = noughtsAndCrossesController.petWin.collectAsState(initial = false)
    val noWin = noughtsAndCrossesController.noWin.collectAsState(initial = false)

    val imageList = mutableListOf<Int>()

    for(row in squares.value) {
        for(square in row) {
            if(square == SquareStates.NOUGHT) {
                imageList.add(R.drawable.baseline_circle_outline_24)
            }
            else if(square == SquareStates.CROSS) {
                imageList.add(R.drawable.baseline_close_24)
            }
            else {
                imageList.add(R.drawable.blank_image)
            }
        }
    }


    RoundBoxInset() {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val (topLeft, topMiddle, topRight, middleLeft, middleMiddle, middleRight, bottomLeft, bottomMiddle, bottomRight, verticalOne, verticalTwo, horizontalOne, horizontalTwo) = createRefs()
            val (finishText, character, speechIcon, needIcon) = createRefs()

            if(playerWin.value || petWin.value || noWin.value) {
                var text = "Draw"
                var faceIcon = R.drawable.neutral_face
                if(playerWin.value) {
                    faceIcon = R.drawable.sad_face
                    text = "You Win"
                } else if(petWin.value) {
                    faceIcon = R.drawable.happy_face
                    text = "Pet Wins"
                }
                val imageSize = (Pet.PET_SIZE * radius).dp
                Image(painter = painterResource(id = R.drawable.fox),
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
                Image(painter = painterResource(id = faceIcon),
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
                Text(text = text, color = MaterialTheme.colors.primary,
                    modifier = Modifier.constrainAs(finishText) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(character.bottom)
                        bottom.linkTo(parent.bottom)
                    })
            }
            else {
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(verticalOne) {
                            start.linkTo(topLeft.end)
                            end.linkTo(topMiddle.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(verticalTwo) {
                            start.linkTo(topMiddle.end)
                            end.linkTo(topRight.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(horizontalOne) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(topLeft.bottom)
                            bottom.linkTo(middleLeft.top)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(horizontalTwo) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(middleLeft.bottom)
                            bottom.linkTo(bottomLeft.top)
                        }
                )
                Image(painter = painterResource(id = imageList[0]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(0, 0) }
                        .constrainAs(topLeft) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                        }
                )
                Image(painter = painterResource(id = imageList[1]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(1, 0) }
                        .constrainAs(topMiddle) {
                            start.linkTo(topLeft.end)
                            end.linkTo(topRight.start)
                            top.linkTo(parent.top)
                        }
                )
                Image(painter = painterResource(id = imageList[2]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(2, 0) }
                        .constrainAs(topRight) {
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                        }
                )
                Image(painter = painterResource(id = imageList[3]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(0, 1) }
                        .constrainAs(middleLeft) {
                            start.linkTo(parent.start)
                            top.linkTo(topLeft.bottom)
                            bottom.linkTo(bottomLeft.top)
                        }
                )
                Image(painter = painterResource(id = imageList[4]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(1, 1) }
                        .constrainAs(middleMiddle) {
                            start.linkTo(middleLeft.end)
                            end.linkTo(middleRight.start)
                            top.linkTo(topLeft.bottom)
                            bottom.linkTo(bottomMiddle.top)
                        }
                )
                Image(painter = painterResource(id = imageList[5]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(2, 1) }
                        .constrainAs(middleRight) {
                            end.linkTo(parent.end)
                            top.linkTo(topRight.bottom)
                            bottom.linkTo(bottomRight.top)
                        }
                )
                Image(painter = painterResource(id = imageList[6]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(0, 2) }
                        .constrainAs(bottomLeft) {
                            start.linkTo(parent.start)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Image(painter = painterResource(id = imageList[7]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(1, 2) }
                        .constrainAs(bottomMiddle) {
                            start.linkTo(bottomLeft.end)
                            end.linkTo(bottomRight.start)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Image(painter = painterResource(id = imageList[8]),
                    contentDescription = "Splash Icon",
                    colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .size((radius * 0.2).dp)
                        .clickable { noughtsAndCrossesController.playerMarkSquare(2, 2) }
                        .constrainAs(bottomRight) {
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                )
            }
        }
    }

}