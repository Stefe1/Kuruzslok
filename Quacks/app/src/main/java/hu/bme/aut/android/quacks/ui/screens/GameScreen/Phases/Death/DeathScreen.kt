package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.MedievalBoard

@Composable
fun DeathScreen(viewModel: DeathScreenViewModel){

    val isReady by viewModel._uiIsReady.collectAsState()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            MedievalBoard(inputString = "Your cauldron has exploded so you have to choose one:", modifier = Modifier.fillMaxWidth().height(80.dp), fontSize=30)
            Row(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), horizontalArrangement = Arrangement.SpaceBetween) {
                Image(painter = painterResource(id=R.drawable.victory_points_framed), contentDescription = "a Button",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxWidth(0.33f).clickable(enabled = !isReady){  viewModel.changePlayerEvalRoute("VICTORY")})

                Image(painter = painterResource(id=R.drawable.shop_framed), contentDescription = "a Button",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxWidth(0.5f).clickable(enabled = !isReady){viewModel.changePlayerEvalRoute("VICTORY")})
            }

        }
    }
}

