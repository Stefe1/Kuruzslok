package hu.bme.aut.android.quacks.ui.screens.Menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.MedievalButton

@Composable
fun MenuScreen(singlePlayer: ()-> Unit, multiPlayer: ()-> Unit){
    Box(){
        Image(painter = painterResource(id=R.drawable.menu_screen), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(top = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            MedievalButton(inputString = "Start a single player game",
                modifier = Modifier.width(500.dp).height(80.dp),
                fontSize=40, onClick = {singlePlayer()})
            Spacer(modifier = Modifier.height(10.dp))
            MedievalButton(inputString = "Start a multiplayer game", modifier = Modifier.width(500.dp).height(80.dp), fontSize=40, onClick = multiPlayer)
        }
    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape" // Itt kérjük a fekvő nézetet
)
@Composable
fun MenuScreenPreview(){
    MenuScreen(singlePlayer = {},multiPlayer={})
}