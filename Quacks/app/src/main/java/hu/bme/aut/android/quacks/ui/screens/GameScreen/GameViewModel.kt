package hu.bme.aut.android.quacks.ui.screens.GameScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository= GameRepository(),
    private val roomId: String,
) : ViewModel() {

    private val roomState = MutableStateFlow(Room())
    val _uiRoomState = roomState.asStateFlow()

    var gameState: LocalGameState = LocalGameState()

    val playerId: String = Firebase.auth.currentUser?.uid ?: throw IllegalStateException("User not authenticated")



    init {

        viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    roomState.update { room }

                }
            }
        }
    }
}




