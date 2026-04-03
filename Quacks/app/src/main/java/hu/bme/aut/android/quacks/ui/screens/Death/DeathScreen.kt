package hu.bme.aut.android.quacks.ui.screens.Death

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.screens.Cauldron.IngredientsScreen

@Composable
fun DeathScreen(){
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            MedievalBoard(inputString = "Your cauldron has exploded so you have to choose one:", modifier = Modifier.fillMaxWidth().height(80.dp), fontSize=30)
            Row(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), horizontalArrangement = Arrangement.SpaceBetween) {
                Image(painter = painterResource(id=R.drawable.victory_points_framed), contentDescription = "a Button",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxWidth(0.33f).clickable(){})

                Image(painter = painterResource(id=R.drawable.shop_framed), contentDescription = "a Button",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxWidth(0.5f))
            }

        }
    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape"
)
@Composable
fun DeathScreenPreview(){
    DeathScreen()
}