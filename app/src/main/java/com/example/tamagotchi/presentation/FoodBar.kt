package com.example.tamagotchi.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.OutlinedCompactChip
import com.example.tamagotchi.R
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.myOutlinedChipBorder


@Composable
fun FoodBar(onClick : ()-> Unit, food: Float, modifier: Modifier = Modifier, enabled: Boolean) {
    OutlinedCompactChip(
        onClick = onClick,
        colors = ChipDefaults.outlinedChipColors(),
        border = myOutlinedChipBorder(),
        modifier = modifier,
        enabled = enabled,
        label = {
            var foodImageTint = MaterialTheme.colors.primary
            if(!enabled) {
                foodImageTint = MaterialTheme.colors.primaryVariant
            }
            val images = mutableListOf(R.drawable.food_icon_100, R.drawable.food_icon_100, R.drawable.food_icon_100, R.drawable.food_icon_100, R.drawable.food_icon_100)
            if(food <= Pet.MAX_STATS * 0.95) {
                images[4] = R.drawable.food_icon_75
            }
            if(food <= Pet.MAX_STATS * 0.9) {
                images[4] = R.drawable.food_icon_50
            }
            if(food <= Pet.MAX_STATS * 0.85) {
                images[4] = R.drawable.food_icon_25
            }
            if(food <= Pet.MAX_STATS * 0.8) {
                images[4] = R.drawable.food_icon_0
            }
            if(food <= Pet.MAX_STATS * 0.75) {
                images[3] = R.drawable.food_icon_75
            }
            if(food <= Pet.MAX_STATS * 0.7) {
                images[3] = R.drawable.food_icon_50
            }
            if(food <= Pet.MAX_STATS * 0.65) {
                images[3] = R.drawable.food_icon_25
            }
            if(food <= Pet.MAX_STATS * 0.6) {
                images[3] = R.drawable.food_icon_0
            }
            if(food <= Pet.MAX_STATS * 0.55) {
                images[2] = R.drawable.food_icon_75
            }
            if(food <= Pet.MAX_STATS * 0.5) {
                images[2] = R.drawable.food_icon_50
            }
            if(food <= Pet.MAX_STATS * 0.45) {
                images[2] = R.drawable.food_icon_25
            }
            if(food <= Pet.MAX_STATS * 0.4) {
                images[2] = R.drawable.food_icon_0
            }
            if(food <= Pet.MAX_STATS * 0.35) {
                images[1] = R.drawable.food_icon_75
            }
            if(food <= Pet.MAX_STATS * 0.3) {
                images[1] = R.drawable.food_icon_50
            }
            if(food <= Pet.MAX_STATS * 0.25) {
                images[1] = R.drawable.food_icon_25
            }
            if(food <= Pet.MAX_STATS * 0.2) {
                images[1] = R.drawable.food_icon_0
            }
            if(food <= Pet.MAX_STATS * 0.15) {
                images[0] = R.drawable.food_icon_75
            }
            if(food <= Pet.MAX_STATS * 0.1) {
                images[0] = R.drawable.food_icon_50
            }
            if(food <= Pet.MAX_STATS * 0.05) {
                images[0] = R.drawable.food_icon_25
            }
            if(food <= Pet.MAX_STATS * 0) {
                images[0] = R.drawable.food_icon_0
            }
            Image(painter = painterResource(id = images[0]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(foodImageTint),)
            Image(painter = painterResource(id = images[1]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(foodImageTint),)
            Image(painter = painterResource(id = images[2]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(foodImageTint),)
            Image(painter = painterResource(id = images[3]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(foodImageTint),)
            Image(painter = painterResource(id = images[4]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(foodImageTint),)
        }
    )
}