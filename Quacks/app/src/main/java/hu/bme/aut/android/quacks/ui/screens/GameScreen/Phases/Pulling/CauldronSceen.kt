package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling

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
import com.google.android.play.integrity.internal.f
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.Flask
import hu.bme.aut.android.quacks.ui.components.GameBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalSwitchableText
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.PopUp
import hu.bme.aut.android.quacks.ui.components.SelectedIngredient
import hu.bme.aut.android.quacks.ui.components.WarningPopUp
import hu.bme.aut.android.quacks.ui.screens.GameScreen.GameViewModel

@Composable
fun CauldronScreen( viewModel: CauldronScreenViewModel){

    val state by viewModel.uiState.collectAsState()
    val ready by viewModel._uiIsReady.collectAsState()
    val localPlayer by viewModel.uiLocalPlayer.collectAsState()
    val currentPlayer by viewModel.uiCurrentPlayer.collectAsState()



    Box(){
        Image(painter = painterResource(id=R.drawable.table), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                GameBoard(modifier = Modifier.width(500.dp).height(400.dp),
                    bubblesData = if (localPlayer) state.cauldron else currentPlayer.cauldron,
                    startingPosition = if (localPlayer) state.startingPosition else currentPlayer.startingPosition,
                    ratBonus = if (localPlayer) state.ratBonus else currentPlayer.ratBonus
                )
            }
        }
        if(localPlayer){
            Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, top = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.Start) {
                if (state.selectedIngredient!=null){
                    SelectedIngredient(modifier = Modifier.width(100.dp).height(100.dp), ingredient = state.selectedIngredient!!)
                }
            }
            Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Start) {
                if (state.selectedIngredient!=null) {
                    MedievalButton(inputString = "Place", modifier = Modifier.width(150.dp).height(80.dp) , fontSize=40, onClick = { viewModel.placeIngredient() } , isEnabled = state.pendingChoices.isNullOrEmpty()&& !ready)
                }
                else{
                    MedievalButton(inputString = "Pull",
                        modifier = Modifier.width(150.dp).height(80.dp),
                        fontSize=40, onClick = {viewModel.drawIngredient()},
                        isEnabled = state.currentBag.isNotEmpty() && !ready && state.pendingChoices.isNullOrEmpty()
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                MedievalButton(inputString = "End Round",
                    modifier = Modifier.width(180.dp).height(80.dp),
                    fontSize=40, isEnabled = state.selectedIngredient==null&&state.pendingChoices.isNullOrEmpty()&&!ready,
                    onClick = {viewModel.changePlayerToReady()})
            }
            Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
                Flask(active = state.hasFlask, onClick = {viewModel.putBackIngredient()})
            }
            Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (!state.pendingChoices.isNullOrEmpty()){
                    PopUp(choices = state.pendingChoices?: emptyList(), onChoiceClicked = {viewModel.applyPopUpChoice(it)}, modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f))
                }

            }
            Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (ready){
                    WarningPopUp ( modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f)){
                        if (state.exploded){
                            MedievalText("Your cauldron has exploded.")
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                        MedievalText("You have to wait until the others finish their round")
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.Center) {
            MedievalSwitchableText(modifier = Modifier.fillMaxWidth(0.5f).fillMaxHeight(0.1f),
                inputString = "${if (localPlayer) "Your" else currentPlayer.playerIdentifier.name +"'s"} cauldron",
                fontSize = 30,
                leftArrow = {viewModel.changePlayerToLeft()},
                rightArrow = {viewModel.changePlayerToRight()} )

        }
    }
}
