package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory

import android.R.attr.data
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.config.GservicesValue.isInitialized
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.converters.ColourConverter
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.display.RatDirection
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.victory.PlayerVictoryData
import hu.bme.aut.android.quacks.factory.BoardFactory.generateEmptyBoard
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VictoryScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private var isInitialized = false
    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val _players = mutableStateOf<Map<String, PlayerVictoryData>>(emptyMap())

    private val _playersUiData = MutableStateFlow<Map<String, PlayerVictoryData>>(emptyMap())
    val playerUi = _playersUiData.asStateFlow()

    private val _roundCounter = MutableStateFlow(1)

    val roundCounter = _roundCounter.asStateFlow()


    val ratMap = mutableMapOf(
        2 to RatDirection.LEFT,
        5 to RatDirection.LEFT,
        9 to RatDirection.LEFT,
        11 to RatDirection.LEFT,
        14 to RatDirection.UP,
        17 to RatDirection.UP,
        19 to RatDirection.UP,
        21 to RatDirection.UP,
        23 to RatDirection.UP,
        25 to RatDirection.UP,
        27 to RatDirection.RIGHT,
        30 to RatDirection.RIGHT,
        34 to RatDirection.RIGHT,
        38 to RatDirection.DOWN,
        40 to RatDirection.DOWN,
        42 to RatDirection.DOWN,
        44 to RatDirection.DOWN,
        46 to RatDirection.DOWN,
        48 to RatDirection.DOWN,
        50 to RatDirection.DOWN
    )

    init {


        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (!isInitialized) {
                        room.players.forEach { (playerId, data) ->
                            _players.value+=  (playerId to PlayerVictoryData(totalVictoryPoint = data.victoryPointsTotal,
                                    thisRoundVictoryPoint = if(data.evalRoute=="SHOP") 0 else data.victoryPointsThisRound,
                                    playerColour = ColourConverter.convertStringToColour(data.colour)
                                ))

                            _playersUiData.update { currentState ->
                                currentState + (playerId to PlayerVictoryData(totalVictoryPoint = data.victoryPointsTotal,
                                    thisRoundVictoryPoint = 0,
                                    playerColour = ColourConverter.convertStringToColour(data.colour)
                                ))
                            }

                        }
                        _roundCounter.update { room.round }
                        isInitialized=true
                        proceedWithSteps()
                    }
                    if (myPlayerData != null) {

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="VICTORY") {
                            endRound(room, playerId, roomId)
                        }
                    }
                }
            }
        }
    }

    private fun proceedWithSteps(){
        val currentState = _players.value
        var hasChange = true
        viewModelScope.launch {
            delay(1000)
            while (hasChange){
                hasChange=false
                _playersUiData.update { currentUIState->
                    currentUIState.mapValues  { (playerId, data) ->
                        if (data.thisRoundVictoryPoint != currentState[playerId]?.thisRoundVictoryPoint){
                            val thisRoundVictoryPoint = data.thisRoundVictoryPoint+1
                            hasChange=true
                            data.copy(thisRoundVictoryPoint = thisRoundVictoryPoint)
                        }
                        else{
                            data
                        }
                    }
                }
                delay(1000)
            }
            changePlayerToReady()
        }
    }

    private fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }



    private fun endRound(room: Room, playerId: String, roomId: String){
        roomObserverJob?.cancel()
        calculateRatBonuses()
        room.players.forEach { string, _ ->
            repository.updatePlayerStatus(roomId, string, false)
            repository.updatePlayerEvalRoute(roomId, string, "DEFAULT")
            repository.updateBlackChips(roomId, string, 0)
            repository.addVictoryPoints(roomId,string,
                _players.value[string]?.thisRoundVictoryPoint ?: 0
            )
            repository.updatePlayerVictoryPointsThisRound(roomId, string, 0)
            if (room.round==5){
                val bonusWhite = IngredientEntity(type = "White", value = 1)
                repository.addIngredientToMasterBag(roomId,string, bonusWhite)
            }
        }
        repository.updateRoomStatus(roomId, "PULLING")
        repository.increaseRoundCount(roomId, playerId, room.round + 1)

    }


    private fun getRatsUpTo(score: Int): Int {
        if (score <= 0) return 0

        val totalRatsPerLoop = ratMap.size
        val loops = (score - 1) / 50
        val remainder = (score - 1) % 50 + 1

        val ratsInRemainder = ratMap.keys.count { it <= remainder }


        return (loops * totalRatsPerLoop) + ratsInRemainder
    }

    private fun calculateRatBonuses(){
        val currentState = _players.value
        var leaderRatCount: Int = 0
        currentState.entries.sortedByDescending { it.value.totalVictoryPoint+it.value.thisRoundVictoryPoint }.forEachIndexed { index, entry ->
            val totalPoints =entry.value.totalVictoryPoint+entry.value.thisRoundVictoryPoint
            if (index==0){
                leaderRatCount = getRatsUpTo(totalPoints)
                repository.updatePlayerRatBonuses(roomId, entry.key, 0)
            }
            else{
                repository.updatePlayerRatBonuses(roomId,
                    entry.key,
                    leaderRatCount-getRatsUpTo(totalPoints))
            }

        }
    }
}