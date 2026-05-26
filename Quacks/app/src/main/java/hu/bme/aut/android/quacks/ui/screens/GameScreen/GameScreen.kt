package hu.bme.aut.android.quacks.ui.screens.GameScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.DeathScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel

@Composable
fun GameScreen(backButton: ()-> Unit, continueButton: ()-> Unit, roomId: String, viewModel: GameViewModel = viewModel{ GameViewModel(roomId = roomId) }){

    val state by viewModel._uiRoomState.collectAsState()

    when(state.status){
        "PULLING" -> {
            val cauldronViewModel: CauldronScreenViewModel = viewModel(key = "cauldron_$roomId") {
                CauldronScreenViewModel(roomId = roomId)
            }
            CauldronScreen(viewModel = cauldronViewModel)
        }
        "REWARDS" -> DeathScreen(roomId)
    }
}