package hu.bme.aut.android.quacks.ui.screens.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LobbyScreenViewModel(private val config: GameConfig?,
    private val repository: GameRepository = GameRepository()
) : ViewModel() {

    private val uuid = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val _username= MutableStateFlow("")
    val uiUsername = _username.asStateFlow()

    private val _lobbyCode= MutableStateFlow("")
    val uiLobbyCode = _lobbyCode.asStateFlow()

    private val playerColours = mutableListOf("Blue", "Red", "Yellow", "Green")

    fun changeUsername(newUsername: String){
        _username.update { newUsername }
    }

    fun changeLobbyCode(newLobbyCode: String){
        _lobbyCode.update { newLobbyCode }
    }

    fun createLobby(): String{
        return repository.createRoom(uuid, _username.value, playerColour = playerColours.random(),config= config ?: throw Exception("No config provided"))
    }
    fun joinLobby() : Boolean
    {
        var success = false
        viewModelScope.launch {
            val room = repository.getRoomOnce(_lobbyCode.value)

            if (room != null) {
                if (room.players.size < 4) {
                    val takenPlayerColours= mutableListOf<String>()
                    room.players.forEach { string, data -> takenPlayerColours.add(data.colour)  }
                    val availableColours = playerColours.filter { !takenPlayerColours.contains(it) }
                    val playerColour = availableColours.random()
                    repository.joinRoom(_lobbyCode.value, uuid, _username.value, playerColour=playerColour)
                    success=true
                }
            }
        }
        return success
    }

    fun clearFields() {
        _username.update { "" }
        _lobbyCode.update { "" }
    }
    fun leaveRoom(){
        repository.leaveRoom(_lobbyCode.value, uuid)
    }

}