package hu.bme.aut.android.quacks.ui.screens.lobby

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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.MedievalTextField
import hu.bme.aut.android.quacks.ui.components.WarningPopUp


@Composable
fun LobbyScreen(backButton: ()-> Unit, continueButton: (String)-> Unit={}, isHost: Boolean = false, config: GameConfig? = null, viewModel: LobbyScreenViewModel = viewModel(key = "${isHost}_${config?.hashCode()}") {
    LobbyScreenViewModel(config, continueButton = continueButton)}    ){

    val userName by viewModel.uiUsername.collectAsState()
    val lobbyCode by viewModel.uiLobbyCode.collectAsState()
    val errorCode by viewModel.uiErrorCode.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.clearFields()
    }

    Box(){
        Image(painter = painterResource(id=R.drawable.menu_screen), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            MedievalTextField(inputString = userName,
                modifier = Modifier
                    .width(500.dp)
                    .height(80.dp),
                fontSize=40, placeholder = "Username",
                onValueChange = {viewModel.changeUsername(it)}
            )
            Spacer(modifier = Modifier.height(50.dp))

            if (!isHost){
                MedievalTextField(inputString = lobbyCode,
                    modifier = Modifier
                        .width(500.dp)
                        .height(80.dp),
                    fontSize=40, placeholder = "Lobby Code",
                    onValueChange = {viewModel.changeLobbyCode(it)}
                )
            }
        }
        Row(modifier = Modifier
            .fillMaxSize()
            .padding(start = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Start) {
            MedievalButton(inputString = "Back", modifier = Modifier
                .width(150.dp)
                .height(80.dp) , fontSize=40, onClick = {
                    if (!isHost){
                        viewModel.leaveRoom()
                    }
                    backButton()
            })
        }
        Row(modifier = Modifier
            .fillMaxSize()
            .padding(start = 10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
            MedievalButton(inputString = "Continue", modifier = Modifier
                .width(150.dp)
                .height(80.dp) , fontSize=40, onClick = {
                    if (isHost){

                        viewModel.createLobby()
                    }
                    else {
                        viewModel.joinLobby()
                    }

                })
        }
        errorCode?.let {
            Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                WarningPopUp ( modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f), onClicked = {viewModel.dismissPopUp()}){
                    MedievalText(inputString = errorCode!!.message)
                }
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
fun LobbyScreenPreview(){
    LobbyScreen(backButton = {}, continueButton = {})
}