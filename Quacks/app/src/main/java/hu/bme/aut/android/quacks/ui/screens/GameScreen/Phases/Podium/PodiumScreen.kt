package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Podium

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.phases.podium.PlayerPodiumData
import hu.bme.aut.android.quacks.data.gamemodel.phases.rubieshop.Enum.PriceTagContent
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.PaperPriceTag
import hu.bme.aut.android.quacks.ui.components.PodiumBoard
import hu.bme.aut.android.quacks.ui.components.Portrait
import hu.bme.aut.android.quacks.ui.components.WarningPopUp
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop.VictoryShopScreenViewModel
import kotlin.collections.chunked
import kotlin.collections.forEach

@Composable
fun PodiumScreen(viewModel: PodiumScreenViewModel, continueButton: ()-> Unit){

    val players by viewModel._uiPlayers.collectAsState()

    Box(){
        Image(
            painter = painterResource(id= R.drawable.podium_town),
            contentDescription = "Tent Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Column(modifier = Modifier.fillMaxHeight().fillMaxWidth(0.5f)) {
                PodiumBoard( players = players, fontSize = 10)
            }
        }


        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(
                inputString = "Continue",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=40,
            ) {
                viewModel.leaveGame(continueButton)
            }
        }
    }

}