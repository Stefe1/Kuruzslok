package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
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
import hu.bme.aut.android.quacks.data.gamemodel.phases.rubieshop.Enum.PriceTagContent
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.PriceTag
import hu.bme.aut.android.quacks.ui.components.RubiePriceTag
import hu.bme.aut.android.quacks.ui.components.WarningPopUp
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.inLobby.InLobbyScreen

@Composable
fun RubieShopScreen(viewModel: RubieShopScreenViewModel){

    val ready by viewModel._uiIsReady.collectAsState()

    val rubieCount by viewModel._uiRubieCount.collectAsState()

    val hasFlask by viewModel._uiIsFlaskFilled.collectAsState()

    Box(){
        Image(
            painter = painterResource(id= R.drawable.rubie_shop),
            contentDescription = "Tent Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Row(modifier = Modifier.fillMaxWidth(0.4f).fillMaxHeight(0.8f), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) {
                RubiePriceTag(modifier = Modifier.fillMaxHeight(0.2f).weight(0.45f), content = PriceTagContent.FLASK)
                Spacer(modifier = Modifier.weight(0.1f))
                RubiePriceTag(modifier = Modifier.fillMaxHeight(0.2f).weight(0.45f), content = PriceTagContent.STARTING)
            }
        }

        Row(modifier = Modifier.fillMaxSize().padding(start =10.dp), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.Bottom) {
            MedievalButton(
                inputString = "Refill your flask",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=30,
                isEnabled = !ready && rubieCount>=2 && !hasFlask
            ) {
                viewModel.fillFlask()

            }
            MedievalButton(
                inputString = "Purchase an extra starting position",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=20,
                isEnabled = !ready && rubieCount>=2
            ) {
                viewModel.buyStartingPosition()
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(
                inputString = "Continue",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=40,
                isEnabled = !ready
            ) {
                viewModel.changePlayerToReady()
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.End) {
            MedievalBoard(modifier = Modifier.width(100.dp).height(100.dp), fontSize=20, inputString = "Rubies: $rubieCount")
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (ready){
                WarningPopUp ( modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f)){
                    MedievalText("You have to wait until the others finish their round")
                }
            }

        }

}
}