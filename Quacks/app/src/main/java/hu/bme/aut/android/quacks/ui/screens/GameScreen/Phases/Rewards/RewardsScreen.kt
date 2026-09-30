package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards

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
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.Flask
import hu.bme.aut.android.quacks.ui.components.GameBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.PopUp
import hu.bme.aut.android.quacks.ui.components.RewardsBook
import hu.bme.aut.android.quacks.ui.components.SelectedIngredient
import hu.bme.aut.android.quacks.ui.components.WarningPopUp
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel

@Composable
fun RewardsScreen( viewModel: RewardsScreenViewModel){

    val state by viewModel.uiState.collectAsState()
    val ready by viewModel._uiIsReady.collectAsState()


    Box(){
        Image(painter = painterResource(id=R.drawable.table), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                RewardsBook(spiderRewards = state.spiderRewards, butterflyRewards = state.butterflyRewards, ghostRewards = state.ghostRewards)
            }
        }

        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
            MedievalButton(inputString = "Continue", modifier = Modifier.width(150.dp).height(80.dp) , fontSize=40, onClick = { viewModel.changePlayerToReady() } , isEnabled =  !ready)
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (!state.pendingChoices.isNullOrEmpty()){
                PopUp(choices = state.pendingChoices!![0], onChoiceClicked = {viewModel.applyPopUpChoice(it)}, modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f))
            }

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
