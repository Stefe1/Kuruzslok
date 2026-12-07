package hu.bme.aut.android.quacks.ui.screens.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.lobby.LobbyErrorCodes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LobbyScreenViewModel(private val config: GameConfig?,
    private val repository: GameRepository = GameRepository(),
    private val continueButton: (String)-> Unit
    ) : ViewModel() {

    private val uuid = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val _username= MutableStateFlow("")
    val uiUsername = _username.asStateFlow()

    private val _lobbyCode= MutableStateFlow("")
    val uiLobbyCode = _lobbyCode.asStateFlow()

    private val playerColours = mutableListOf("Blue", "Red", "Yellow", "Green")

    private val errorCode = MutableStateFlow<LobbyErrorCodes?>(null)
    val uiErrorCode = errorCode.asStateFlow()

    fun changeUsername(newUsername: String){
        _username.update { newUsername }
    }

    fun changeLobbyCode(newLobbyCode: String){
        _lobbyCode.update { newLobbyCode }
    }

    fun createLobby(){
        if (_username.value.isEmpty()){
            errorCode.update { LobbyErrorCodes.NAME_EMPTY }
            return
        }
        val roomId = repository.createRoom(uuid, _username.value, playerColour = playerColours.random(),config= config ?: throw Exception("No config provided"))
        continueButton(roomId)
    }
    fun joinLobby()
    {
        if (_username.value.isEmpty()){
            errorCode.update { LobbyErrorCodes.NAME_EMPTY }
            return
        }
        else if (_lobbyCode.value.isEmpty()){
            errorCode.update { LobbyErrorCodes.LOBBY_CODE_EMPTY }
            return
        }
        viewModelScope.launch {
            val room = repository.getRoomOnce(_lobbyCode.value)

            if (room != null) {
                if (room.players.size < 4) {
                    val matchingName = room.players.filter { it.value.name == _username.value }
                    if (matchingName.isEmpty()){
                        val takenPlayerColours= mutableListOf<String>()
                        room.players.forEach { string, data -> takenPlayerColours.add(data.colour)  }
                        val availableColours = playerColours.filter { !takenPlayerColours.contains(it) }
                        val playerColour = availableColours.random()
                        repository.joinRoom(_lobbyCode.value, uuid, _username.value, playerColour=playerColour)
                        continueButton(_lobbyCode.value)
                    }
                    else {
                        errorCode.update { LobbyErrorCodes.NAME_TAKEN }
                    }
                }
                else {
                    errorCode.update { LobbyErrorCodes.LOBBY_FULL }
                }
            }
            else {
                errorCode.update { LobbyErrorCodes.NON_EXISTENT_ROOM }
            }
        }
    }

    fun dismissPopUp(){
        errorCode.update { null }
    }

    fun clearFields() {
        _username.update { "" }
        _lobbyCode.update { "" }
    }
    fun leaveRoom(){
        repository.leaveRoom(_lobbyCode.value, uuid)
    }

}