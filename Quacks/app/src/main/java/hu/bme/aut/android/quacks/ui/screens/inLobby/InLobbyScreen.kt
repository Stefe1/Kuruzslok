package hu.bme.aut.android.quacks.ui.screens.inLobby

import android.R.attr.bottom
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
import androidx.compose.runtime.LaunchedEffect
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
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.ui.components.LobbyBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalTextField
import hu.bme.aut.android.quacks.ui.screens.lobby.LobbyScreenViewModel

@Composable
fun InLobbyScreen(backButton: ()-> Unit,
                  continueButton: (String)-> Unit,
                  roomId: String,
                  viewModel: InLobbyScreenViewModel = viewModel(key = roomId) {InLobbyScreenViewModel( roomId = roomId)}){

    val state by viewModel.uiState.collectAsState()
    val isHost by viewModel.uiIsHost.collectAsState()

    LaunchedEffect(state.status) {
        if (state.status == "PULLING") {
            continueButton(roomId)
        } else if (state.status == "ABORTED") {
            backButton()
        }
    }

    Box(){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            LobbyBoard(modifier = Modifier.fillMaxWidth(0.7f), lobbyCode = roomId, players = state.players.values.toList())
        }
        Row(modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 10.dp, start = 10.dp), verticalAlignment = Alignment.Bottom) {
            MedievalButton(inputString = "Back", fontSize = 35, modifier = Modifier.fillMaxWidth(0.20f).fillMaxHeight(0.15f), onClick = {backButton()})
        }
        if (isHost){
            Row(modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 10.dp,end = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
                MedievalButton(inputString = "Start Game", fontSize = 35, modifier = Modifier.fillMaxWidth(0.20f).fillMaxHeight(0.15f),
                    onClick = {
                        viewModel.startGame()
                    continueButton(roomId)
                })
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
fun InLobbyScreenPreview(){
    InLobbyScreen(backButton = {}, continueButton = {},"abcd")
}

