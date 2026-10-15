package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Podium

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.podium.PlayerPodiumData
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PodiumScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val players = MutableStateFlow<List<PlayerPodiumData>>(emptyList())

    val _uiPlayers = players.asStateFlow()

    private var initialized = MutableStateFlow(false)

    init {

        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        isReady.update { myPlayerData.ready }

                        if (!initialized.value){
                            val initialPlayers = room.players.values.map {
                                PlayerPodiumData(it.colour, it.name, it.victoryPointsTotal)
                            }

                            val rankedPlayers = initialPlayers.map { player ->
                                val strictlyLowerCount = initialPlayers.count { it.totalVictoryPoint < player.totalVictoryPoint }
                                val calculatedPlacement = 4 - strictlyLowerCount
                                player.copy(placement = calculatedPlacement)
                            }
                            val finalSortedPlayers = rankedPlayers.sortedBy { it.placement }

                            players.update { finalSortedPlayers }
                            initialized.update { true }
                        }
                    }
                }
            }
        }
    }




    fun leaveGame(onLeaveComplete: () -> Unit) {
        roomObserverJob?.cancel()
        repository.removePlayerOrDeleteRoom(roomId, playerId) {
            onLeaveComplete()
        }
    }

}