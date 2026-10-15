package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop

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
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.rubieshop.Enum.PriceTagContent
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.PaperPriceTag
import hu.bme.aut.android.quacks.ui.components.WarningPopUp

@Composable
fun VictoryShopScreen( viewModel: VictoryShopScreenViewModel){

    val ready by viewModel._uiIsReady.collectAsState()

    val rubieCount by viewModel._uiRubieCount.collectAsState()

    val scoreCount by viewModel._uiScoreCount.collectAsState()

    Box(){
        Image(
            painter = painterResource(id= R.drawable.rubie_shop),
            contentDescription = "Tent Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Row(modifier = Modifier.fillMaxWidth(0.4f).fillMaxHeight(0.8f), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) {
                PaperPriceTag(modifier = Modifier.fillMaxHeight(0.2f).weight(0.45f), content = PriceTagContent.SCORE_FOR_VICTORY_POINTS)
                Spacer(modifier = Modifier.weight(0.1f))
                PaperPriceTag(modifier = Modifier.fillMaxHeight(0.2f).weight(0.45f), content = PriceTagContent.RUBIE_FOR_VICTORY_POINTS)
            }
        }

        Row(modifier = Modifier.fillMaxSize().padding(start =10.dp), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.Bottom) {
            MedievalButton(
                inputString = "Purchase victory points from score",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=20,
                isEnabled = !ready && scoreCount>=5
            ) {
                viewModel.buyVictoryPointsFromScore()

            }
            MedievalButton(
                inputString = "Purchase victory points from rubies",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=20,
                isEnabled = !ready && rubieCount>=2
            ) {
                viewModel.buyVictoryPointsFromRubies()
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(
                inputString = "Continue",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=40,
            ) {
                viewModel.changePlayerToReady()
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.Start) {
            MedievalBoard(modifier = Modifier.width(100.dp).height(100.dp), fontSize=20, inputString = "Score to spend: $scoreCount")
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