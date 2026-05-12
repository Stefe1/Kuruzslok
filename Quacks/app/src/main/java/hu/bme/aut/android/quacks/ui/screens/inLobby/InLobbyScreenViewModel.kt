package hu.bme.aut.android.quacks.ui.screens.inLobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InLobbyScreenViewModel(private val repository: GameRepository = GameRepository(),
    private val roomId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<Room>(Room())
    val uiState = _uiState.asStateFlow()

    private val uuid = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val _isHost = MutableStateFlow(false)

    val uiIsHost = _isHost.asStateFlow()

    init {

        viewModelScope.launch {
            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    _uiState.update{room}
                    _isHost.update { _uiState.value.hostId==uuid }
                }
                else{
                    _uiState.update{it.copy(status = "ABORTED")}
                }
            }
        }
    }

    fun startGame() {
        viewModelScope.launch {
            repository.updateRoomStatus(roomId, "PULLING")
        }
    }

}

