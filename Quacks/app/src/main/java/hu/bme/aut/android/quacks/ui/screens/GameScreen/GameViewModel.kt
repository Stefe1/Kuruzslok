package hu.bme.aut.android.quacks.ui.screens.GameScreen

import android.R.attr.type
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.Field
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.IngredientRule
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

class GameViewModel(
    private val repository: GameRepository= GameRepository(),
    private val roomId: String,
) : ViewModel() {


    private val _uiState = MutableStateFlow(LocalGameState())
    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()
    val uiState = _uiState.asStateFlow()

    private val roomState = MutableStateFlow(Room())
    val _uiRoomState = roomState.asStateFlow()

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private var isBagInitialized = false

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    init {

        _uiState.update { it.copy(cauldron = generateEmptyBoard()) }

        viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    roomState.update { room }

                    val myPlayerData = room.players[playerId]
                    if (activeRules.isEmpty()){
                        activeRules= RuleFactory.buildRules(room.gameConfig)
                    }
                    if (myPlayerData != null) {
                        _uiState.update { it.copy(remotePlayerData = myPlayerData) }
                        isReady.update { myPlayerData.ready }

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId) {
                            repository.updateRoomStatus(roomId, "REWARDS")
                            room.players.forEach { string, data ->  repository.updatePlayerStatus(roomId, string, false)}
                        }

                        val isPullingPhase = room.status == "PULLING"

                        if (isPullingPhase && !isBagInitialized) {
                            startRound()
                            isBagInitialized = true
                        }
                    }
                }
            }
        }
    }


    private fun startRound() {
        _uiState.update { currentState ->
            currentState.copy(
                currentBag = initBag(currentState.remotePlayerData.masterBag)
            )
        }
    }


    fun drawIngredient() {
        val currentState = _uiState.value
        if (currentState.currentBag.isEmpty()) return // Ha üres a zsák, nem csinálunk semmit


        val drawnChip = currentState.currentBag.first()
        val remainingBag = currentState.currentBag.drop(1)


        val stateWithoutChip = currentState.copy(currentBag = remainingBag, selectedIngredient = drawnChip)
        _uiState.value = stateWithoutChip

    }

    fun putBackIngredient(){
        val currentState = _uiState.value

        val drawnChip = currentState.selectedIngredient ?: return

        val newBag = (currentState.currentBag + drawnChip).shuffled()

        _uiState.value = currentState.copy(
            currentBag = newBag,
            selectedIngredient = null,
            hasFlask = false
        )
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }

    fun placeIngredient(ingredientToPlace: Ingredient? = _uiState.value.selectedIngredient){
        val currentState = _uiState.value

        @Suppress("UNCHECKED_CAST")
        val rule = activeRules[ingredientToPlace!!::class] as? IngredientRule<Ingredient>

        val newState = rule?.execute(currentState, ingredientToPlace)

        if (newState != null) {
            _uiState.value = newState.copy(selectedIngredient = null)

            repository.updatePlayerPosition(
                roomId = roomId,
                playerId = playerId,
                newPosition = newState.currentPosition
            )
            if (newState.exploded || newState.currentBag.isEmpty()) {
                changePlayerToReady()
            }
        }

    }

    private fun generateEmptyBoard(): List<Field> {
        val victoryPointIncreases = intArrayOf(6, 10, 14, 18, 22, 26, 29, 32, 35, 38, 41, 44, 48, 51, 53)
        val rubies = setOf(5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52)

        var currentBuyingPower = 0
        var currentVictoryPoint = 0

        return List(54) { i ->
            if (currentVictoryPoint < victoryPointIncreases.size && i == victoryPointIncreases[currentVictoryPoint]) {
                currentVictoryPoint++
            }


            if ((i > 0 && i < 15) || i % 2 == 1) {
                currentBuyingPower += if (i == 53) 2 else 1
            }


            Field(
                ingredient = null, // Alapból üres minden mező
                hasRuby = rubies.contains(i),

                score = currentBuyingPower,
                victoryPoint = currentVictoryPoint
            )
        }
    }

    private fun initBag(masterBag: List<IngredientEntity>): List<Ingredient> {
        return masterBag.map { ingredientEntity ->
            RuleFactory.createIngredient(ingredientEntity.type, ingredientEntity.value)
        }.shuffled()
    }

    fun applyPopUpChoice(stateTransformer: (LocalGameState) -> LocalGameState) {

        _uiState.update { currentState ->
            val newState = stateTransformer(currentState)
            newState.copy(pendingChoices = null)
        }

        val comboIngredient = _uiState.value.nextIngredient

        if (comboIngredient != null) {
            _uiState.update { it.copy(nextIngredient = null) }

            placeIngredient(comboIngredient)
        } else {
            repository.updatePlayerPosition(
                roomId = roomId,
                playerId = playerId,
                newPosition = _uiState.value.currentPosition
            )
        }
    }



}