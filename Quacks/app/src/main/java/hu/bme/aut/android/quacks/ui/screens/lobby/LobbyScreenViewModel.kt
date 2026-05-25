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

    fun changeUsername(newUsername: String){
        _username.update { newUsername }
    }

    fun changeLobbyCode(newLobbyCode: String){
        _lobbyCode.update { newLobbyCode }
    }

    fun createLobby(): String{
        return repository.createRoom(uuid, _username.value, config ?: throw Exception("No config provided"))
    }
    fun joinLobby() : Boolean
    {
        var success = false
        viewModelScope.launch {
            // 1. Lekérjük a szoba állapotát EGYETLEN EGYSZER
            val room = repository.getRoomOnce(_lobbyCode.value)

            if (room != null) {
                // 2. Ellenőrizzük, hogy van-e hely
                if (room.players.size < 4) {
                    // 3. Ha van, csatlakozunk!
                    repository.joinRoom(_lobbyCode.value, uuid, _username.value)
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