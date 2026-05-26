package hu.bme.aut.android.quacks.ui.screens.GameScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.CauldronScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.DeathScreen

@Composable
fun GameScreen(backButton: ()-> Unit, continueButton: ()-> Unit, roomId: String, viewModel: GameViewModel = viewModel{ GameViewModel(roomId = roomId) }){

    val state by viewModel._uiRoomState.collectAsState()

    when(state.status){
        "PULLING" -> CauldronScreen(viewModel)
        "REWARDS" -> DeathScreen(roomId)
    }
}