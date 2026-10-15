package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import hu.bme.aut.android.quacks.R

@Composable
fun Portrait(modifier: Modifier, colour: String, placementNumber: Int, playerName: String, fontSize: Int = 30){
    val iconId = when (colour) {
        "Blue" -> R.drawable.portrait_blue
        "Red" -> R.drawable.portrait_red
        "Yellow" -> R.drawable.portrait_yellow
        "Green" -> R.drawable.portrait_green
        else -> throw Exception("Invalid colour")
    }
    val placement = when (placementNumber) {
        1 -> "First place"
        2 -> "Second place"
        3 -> "Third place"
        4 -> "Fourth place"
        else -> throw Exception("Invalid placement")
    }
    Box(modifier=modifier){
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=iconId), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.Top, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight(0.2f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            MedievalText(inputString = placement, fontSize = fontSize)
        }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
            MedievalText(inputString = playerName, fontSize = fontSize)
        }
    }
}

@Preview
@Composable
fun PortraitPreview(){
    Portrait(modifier = Modifier.fillMaxWidth(0.5f).fillMaxHeight(0.5f), colour = "Green", placementNumber = 1, playerName = "Valaki")
}