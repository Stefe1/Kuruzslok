package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VictoryShopScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
    private val localGameState: LocalGameState,
    private val playerId: String
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val rubieCount = MutableStateFlow(0)

    val _uiRubieCount = rubieCount.asStateFlow()

    private val scoreCount = MutableStateFlow(0)

    val _uiScoreCount = scoreCount.asStateFlow()

    init {
        val currentPosition = if (localGameState.currentPosition !=localGameState.cauldron.lastIndex) localGameState.currentPosition+1 else localGameState.currentPosition
        scoreCount.update { localGameState.cauldron[currentPosition].score  }

        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        isReady.update { myPlayerData.ready }
                        rubieCount.update { myPlayerData.rubies }

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="VICTORYSHOP") {
                            endRound(room, playerId, roomId)
                        }
                    }
                }
            }
        }
    }

    fun buyVictoryPointsFromRubies(){
        if (rubieCount.value<2)
            return
        repository.addVictoryPoints(roomId, playerId, 1)
        repository.addRubies(roomId, playerId, -2)
    }

    fun buyVictoryPointsFromScore(){
        if (scoreCount.value<5)
            return
        repository.addVictoryPoints(roomId, playerId, 1)
        scoreCount.update { it - 5 }
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }



    private fun endRound(room: Room, playerId: String, roomId: String){
        roomObserverJob?.cancel()
        room.players.forEach { string, _ ->
            repository.updatePlayerStatus(roomId, string, false)
        }
        repository.updateRoomStatus(roomId, "PODIUM")

    }

}