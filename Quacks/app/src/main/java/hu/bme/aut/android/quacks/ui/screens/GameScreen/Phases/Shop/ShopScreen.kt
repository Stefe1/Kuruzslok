package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel

@Composable
fun ShopScreen(viewModel: ShopScreenViewModel){
    Box(){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(start =10.dp), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Purchase", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40) {  }
        }

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Board(icon =painterResource(id=R.drawable.buborek_nagy), width = 500, height = 250)
        }
        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Continue", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40) {  }
        }
    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape"
)
@Composable
fun ShopScreenPreview(){
    ShopScreen(viewModel = ShopScreenViewModel(gameState = LocalGameState(), roomId = "123"))
}