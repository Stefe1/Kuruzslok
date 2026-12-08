package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RubieShopScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
    private val playerId: String
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val rubieCount = MutableStateFlow(0)

    val _uiRubieCount = rubieCount.asStateFlow()

    private val isFlaskFilled = MutableStateFlow(false)

    val _uiIsFlaskFilled = isFlaskFilled.asStateFlow()

    init {


        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        isReady.update { myPlayerData.ready }
                        rubieCount.update { myPlayerData.rubies }
                        isFlaskFilled.update { myPlayerData.hasFlask }


                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="RUBIESHOP") {
                            endRound(room, playerId, roomId)
                        }
                    }
                }
            }
        }
    }

    fun buyStartingPosition(){
        if (rubieCount.value <2)
            return
        repository.addStartingPosition(roomId, playerId, 1)
        repository.addRubies(roomId, playerId, -2)
    }

    fun fillFlask(){
        if (isFlaskFilled.value||rubieCount.value <2)
            return
        repository.updatePlayerFlask(roomId, playerId, true)
        repository.addRubies(roomId, playerId, -2)
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }



    private fun endRound(room: Room, playerId: String, roomId: String){
        roomObserverJob?.cancel()
        room.players.forEach { string, _ ->
            repository.updatePlayerStatus(roomId, string, false)
            repository.updatePlayerEvalRoute(roomId, string, "DEFAULT")
            repository.updateBlackChips(roomId, string, 0)
            repository.updatePlayerVictoryPointsThisRound(roomId, string, 0)
            if (room.round==5){
                val bonusWhite = IngredientEntity(type = "White", value = 1)
                repository.addIngredientToMasterBag(roomId,string, bonusWhite)
            }
            repository.updatePlayerCauldron(roomId, string, emptyList())
        }

        repository.updateRoomStatus(roomId, "PULLING")
        repository.increaseRoundCount(roomId, playerId, room.round + 1)

    }

}