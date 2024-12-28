package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.constraintlayout.compose.ConstrainedLayoutReference
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.example.tamagotchi.R
import com.example.tamagotchi.data.MinigameStates
import com.example.tamagotchi.drivers.ConnectFourController
import com.example.tamagotchi.drivers.ConnectFourSquares
import com.example.tamagotchi.drivers.SquareStates

@Composable
fun ConnectFourScreen(controller: ConnectFourController) {
    val radius =
        LocalConfiguration.current.screenWidthDp.coerceAtMost(LocalConfiguration.current.screenHeightDp)

    val squares = controller.squares.collectAsState(initial = mutableListOf(
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
        mutableListOf(ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK, ConnectFourSquares.BLANK),
    ))

    val winCondition = controller.winCondition.collectAsState(initial = MinigameStates.ONGOING)

    val imageColumns = mutableListOf<MutableList<Int>>()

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

            for(column in squares.value[0]) {
                columns.add(createRef())
            }
            val (endScreen) = createRefs()
            val (vert1, vert2, vert3, vert4, vert5, hori1, hori2, hori3, hori4, hori5) = createRefs()

            GameEndScreen(state = winCondition.value, modifier = Modifier
                .fillMaxSize()
                .constrainAs(endScreen) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                }, restartBehaviour = {controller.resetGame()})
            if(winCondition.value == MinigameStates.ONGOING) {
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(vert1) {
                            start.linkTo(parent.start)
                            end.linkTo(vert2.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(vert2) {
                            start.linkTo(vert1.end)
                            end.linkTo(vert3.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(vert3) {
                            start.linkTo(vert2.end)
                            end.linkTo(vert4.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(vert4) {
                            start.linkTo(vert3.end)
                            end.linkTo(vert5.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .height((radius * 0.9).dp)
                        .width(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(vert5) {
                            start.linkTo(vert4.end)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )

                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(hori1) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(hori2.top)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(hori2) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(hori1.bottom)
                            bottom.linkTo(hori3.top)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(hori3) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(hori2.bottom)
                            bottom.linkTo(hori4.top)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(hori4) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(hori3.bottom)
                            bottom.linkTo(hori5.top)
                        }
                )
                Text(text = "",
                    modifier = Modifier
                        .width((radius * 0.9).dp)
                        .height(1.dp)
                        .background(MaterialTheme.colors.primaryVariant)
                        .constrainAs(hori5) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(hori4.bottom)
                            bottom.linkTo(parent.bottom)
                        }
                )
                for(i in columns.indices) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxHeight()
                            .constrainAs(columns[i]) {
                                if(i == 0) {
                                    start.linkTo(parent.start)
                                }
                                else {
                                    start.linkTo(columns[i - 1].end)
                                }
                                if(i == columns.size - 1) {
                                    end.linkTo(parent.end)
                                }
                                else {
                                    end.linkTo(columns[i + 1].start)
                                }
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    ) {
                        for(j in 0..<squares.value.size) {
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