package hu.bme.aut.android.quacks.ui.screens.Cauldron

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.BubbleInfo
import hu.bme.aut.android.quacks.ui.components.Flask
import hu.bme.aut.android.quacks.ui.components.GameBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.SelectedIngredient

@Composable
fun IngredientsScreen(){

    val selected = remember { mutableStateOf(true) }


    val testBubbles = remember {
        List(55) { i ->
            BubbleInfo(
                score = i,
                victoryPoint = if (i % 5 == 0) i + 10 else 0,
                hasRuby = i % 7 == 0
            )
        }
    }


    Box(){
        Image(painter = painterResource(id=R.drawable.table), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                GameBoard(modifier = Modifier.width(500.dp).height(400.dp),bubblesData = testBubbles)
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, top = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.Start) {
            if (selected.value){
                SelectedIngredient(modifier = Modifier.width(100.dp).height(100.dp))
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Start) {
            if (selected.value) {
                MedievalButton(inputString = "Place", modifier = Modifier.width(150.dp).height(80.dp) , fontSize=40)
            }
            else{
                MedievalButton(inputString = "Pull", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40)
            }
            Spacer(modifier = Modifier.width(10.dp))
            MedievalButton(inputString = "End Round", modifier = Modifier.width(180.dp).height(80.dp), fontSize=40, isEnabled = !selected.value)
        }
        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
            Flask()
        }
    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape" // Itt kérjük a fekvő nézetet
)
@Composable
fun IngredientsScreenPreview(){
    IngredientsScreen()
}