package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstrainedLayoutReference
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.data.MinigameStates
import com.example.tamagotchi.drivers.ConnectFourController
import com.example.tamagotchi.drivers.ConnectFourSquares

@Composable
fun ConnectFourScreen(controller: ConnectFourController) {
    val squares = controller.squares.collectAsState(initial = controller.getInitialSquareState())

    val winCondition = controller.winCondition.collectAsState(initial = MinigameStates.ONGOING)

    val imageColumns = mutableListOf<MutableList<Int>>()

    //Assumes there is at least one row
    for(column in squares.value[0]) {
        imageColumns.add(mutableListOf())
    }
    for(row in squares.value) {
        for(i in row.indices) {
            if(row[i] == ConnectFourSquares.PLAYER) {
                imageColumns[i].add(R.drawable.baseline_circle_outline_24)
            }
            else if(row[i] == ConnectFourSquares.PET) {
                imageColumns[i].add(R.drawable.baseline_remove_circle_outline_24)
            }
            else {
                imageColumns[i].add(R.drawable.baseline_close_24)
            }
        }
    }


    RoundBoxInset() {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val columns = mutableListOf<ConstrainedLayoutReference>()

            val verticalDividers = mutableListOf<ConstrainedLayoutReference>()
            val horizontalDividers = mutableListOf<ConstrainedLayoutReference>()
            //Create one fewer divider than there are rows
            for(i in 0..<squares.value.size - 1) {
                horizontalDividers.add(createRef())
            }
            //Create one fewer divider than there are columns
            for(i in 0..<squares.value[0].size) {
                if(i != 0) {
                    verticalDividers.add(createRef())
                }
                columns.add(createRef())
            }

            val endScreen = createRef()

            GameEndScreen(state = winCondition.value, modifier = Modifier
                .fillMaxSize()
                .constrainAs(endScreen) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                }, restartBehaviour = {controller.resetGame()})
            if(winCondition.value == MinigameStates.ONGOING) {
                //Vertical dividers
                for(i in verticalDividers.indices) {
                    Text(text = "",
                        modifier = Modifier
                            .width(1.dp)
                            .background(MaterialTheme.colors.primaryVariant)
                            .constrainAs(verticalDividers[i]) {
                                if(i == 0) {
                                    start.linkTo(columns.first().start)
                                } else {
                                    start.linkTo(verticalDividers[i - 1].end)
                                }
                                if(i == verticalDividers.lastIndex) {
                                    end.linkTo(columns.last().end)
                                } else {
                                    end.linkTo(verticalDividers[i + 1].start)
                                }
                                top.linkTo(columns.first().top)
                                bottom.linkTo(columns.first().bottom)
                                height = Dimension.fillToConstraints
                            }
                    )
                }
                //Horizontal Dividers
                for(i in horizontalDividers.indices) {
                    Text(text = "",
                        modifier = Modifier
                            .height(1.dp)
                            .background(MaterialTheme.colors.primaryVariant)
                            .constrainAs(horizontalDividers[i]) {
                                start.linkTo(columns.first().start)
                                end.linkTo(columns.last().end)
                                if(i == 0) {
                                    top.linkTo(columns.first().top)
                                } else {
                                    top.linkTo(horizontalDividers[i - 1].bottom)
                                }
                                if(i == horizontalDividers.lastIndex) {
                                    bottom.linkTo(columns.first().bottom)
                                } else {
                                    bottom.linkTo(horizontalDividers[i + 1].top)
                                }
                                width = Dimension.fillToConstraints
                            }
                    )
                }
                //Squares
                for(i in columns.indices) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .wrapContentSize(unbounded = true)
                            .constrainAs(columns[i]) {
                                if(i == 0) {
                                    start.linkTo(parent.start)
                                } else {
                                    start.linkTo(columns[i - 1].end)
                                }
                                if(i == columns.lastIndex) {
                                    end.linkTo(parent.end)
                                } else {
                                    end.linkTo(columns[i + 1].start)
                                }
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    ) {
                        for(j in squares.value.indices) {
                            Image(painter = painterResource(id = imageColumns[i][j]),
                                contentDescription = "",
                                colorFilter = ColorFilter.tint(MaterialTheme.colors.primary),
                                modifier = Modifier
                                    .clickable { controller.playerMarkSquare(i) }
                            )
                        }
                    }
                }
            }
        }
    }

}