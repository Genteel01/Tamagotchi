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
import com.example.tamagotchi.data.Pet
import com.example.tamagotchi.presentation.theme.myOutlinedChipBorder


@Composable
fun StatsBar(onClick : ()-> Unit, stat: Float, modifier: Modifier = Modifier, enabled: Boolean, statImages: List<Int>) {
    OutlinedCompactChip(
        onClick = onClick,
        colors = ChipDefaults.outlinedChipColors(),
        border = myOutlinedChipBorder(),
        modifier = modifier,
        enabled = enabled,
        label = {
            var imageTint = MaterialTheme.colors.primary
            if(!enabled) {
                imageTint = MaterialTheme.colors.primaryVariant
            }
            val images = mutableListOf(statImages[0], statImages[0], statImages[0], statImages[0], statImages[0])

            if(statImages.size > 1) {
                val offset = (1f / (statImages.size - 1f)) / images.size
                var topRange = 1f - offset
                for(image in images.indices.reversed()) {
                    for(i in 0..<(statImages.size - 1))
                    {
                        if(stat <= Pet.MAX_STATS * (topRange - (offset * i))) {
                            images[image] = statImages[i + 1]
                        }
                    }
                    topRange -= 1f / images.size
                }
            }


            Image(painter = painterResource(id = images[0]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.5.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(imageTint),)
            Image(painter = painterResource(id = images[1]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.5.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(imageTint),)
            Image(painter = painterResource(id = images[2]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.5.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(imageTint),)
            Image(painter = painterResource(id = images[3]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.5.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(imageTint),)
            Image(painter = painterResource(id = images[4]), contentDescription = "Splash Icon", Modifier.padding(horizontal = 0.5.dp, vertical = 6.dp), colorFilter = ColorFilter.tint(imageTint),)
        }
    )
}