package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.factory.BoardFactory.generateEmptyBoard
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.map
import kotlin.reflect.KClass

class RewardsScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val gameState: LocalGameState,
    private val roomId: String,
    private val playerId: String,
    private val onScreenSwitch: (LocalGameState)-> Unit
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private val _uiState = MutableStateFlow(RewardsState(localGameState = gameState))
    val uiState = _uiState.asStateFlow()

    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()



    private var isEvaluated = false

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    init {
        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    if (activeRules.isEmpty()){
                        activeRules= RuleFactory.buildRules(room.gameConfig)
                    }
                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        isReady.update { myPlayerData.ready }

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="REWARDS") {
                            roomObserverJob?.cancel()

                            room.players.forEach { string, data ->  repository.updatePlayerStatus(roomId, string, false)}

                            repository.updateRoomStatus(roomId, "DEATH")

                        }

                        if ( !isEvaluated) {
                            isEvaluated = true
                            evaluateRewards(room.players)

                        }
                    }
                }
            }
        }
    }


    private fun evaluateRewards(allPlayers: Map<String, PlayerData>) {

        var accumulatedRewards = RewardsState(localGameState = gameState)

        gameState.evalFunctions.forEach { ingredient ->
            val rule = activeRules[ingredient::class]

            if (rule is EvaluateRule<*>) {
                @Suppress("UNCHECKED_CAST")
                val evalRule = rule as EvaluateRule<Ingredient>


                accumulatedRewards = evalRule.evaluateAtEnd(
                    state = gameState,
                    ingredient = ingredient,
                    repository = repository,
                    roomId = roomId,
                    playerId = playerId,
                    allPlayers = allPlayers,
                    currentRewards = accumulatedRewards
                )
            }
        }

        if (accumulatedRewards.localGameState.cauldron != uiState.value.localGameState.cauldron){
            onScreenSwitch(accumulatedRewards.localGameState)
            val newState = accumulatedRewards.localGameState
            val currentCauldron = newState.cauldron.mapIndexedNotNull { index, field ->
                field.ingredient?.let { ingredient ->
                    FieldEntity(
                        fieldNumber = index,
                        ingredient = IngredientConverter.createIngredientEntity(ingredient, ingredient.value)
                    )
                }
            }
            repository.updatePlayerCauldron(roomId, playerId, currentCauldron)
        }

        _uiState.value = accumulatedRewards
    }

    fun changePlayerToReady(){

        val localGameState = _uiState.value.localGameState
        val currentPosition = if (localGameState.currentPosition !=localGameState.cauldron.lastIndex) localGameState.currentPosition+1 else localGameState.currentPosition
        val scoreThisRound = localGameState.cauldron[currentPosition].victoryPoint
        val isItARubyField = localGameState.cauldron[currentPosition].hasRuby
        repository.addVictoryPointsThisRound(roomId, playerId, scoreThisRound)
        if (isItARubyField){
            repository.addRubies(roomId, playerId, 1)
        }
        repository.updatePlayerStatus(roomId, playerId, true)
    }

    fun applyPopUpChoice(stateTransformer: (RewardsState) -> RewardsState) {

        _uiState.update { currentState ->
            val newState = stateTransformer(currentState)
            newState.copy()
        }

    }


}