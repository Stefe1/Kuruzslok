package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R

@Composable
fun RoundCounter(modifier: Modifier, roundCounter: Int, fontSize: Int){
    Box(modifier=modifier, contentAlignment = Alignment.Center){
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.flame), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
        MedievalText(inputString = roundCounter.toString(), fontSize = fontSize, color = Color.Yellow)
    }
}

@Preview
@Composable
fun RoundCounterPreview(){
    RoundCounter(modifier = Modifier.width(100.dp).height(120.dp), roundCounter = 1, 150)
}