package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeathScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
    private val localGameState: LocalGameState
    ) : ViewModel() {


    private var roomObserverJob: Job? = null


    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    init {
        val explosionProtection = localGameState.optionalVariables["PROTECTION"] ?: 0
        if (!localGameState.exploded||(explosionProtection>0)){
            changePlayerToReady()
        }

        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {


                        isReady.update { myPlayerData.ready }
                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="DEATH") {
                            roomObserverJob?.cancel()
                            room.players.forEach { (string, data) ->  repository.updatePlayerStatus(roomId, string, false)}

                            repository.updateRoomStatus(roomId, "SHOP")
                        }
                    }
                }
            }
        }
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }

    fun changePlayerEvalRoute(evalRoute: String){
        changePlayerToReady()
        repository.updatePlayerEvalRoute(roomId,playerId, evalRoute)
    }

}