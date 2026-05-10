package hu.bme.aut.android.quacks.ui.screens.GameScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.android.quacks.data.Field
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
    private val activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>>,
    private val repository: GameRepository,
    private val roomId: String,
    private val playerId: String
) : ViewModel() {


    private val _uiState = MutableStateFlow(LocalGameState())
    val uiState = _uiState.asStateFlow()

    init {

        _uiState.update { it.copy(cauldron = generateEmptyBoard()) }

        viewModelScope.launch {
            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    val myPlayerData = room.players[playerId]

                    if (myPlayerData != null) {
                        _uiState.update { it.copy(remotePlayerData = myPlayerData) }


                        val isPullingPhase = room.status == "PULLING_CHIPS"
                        val isBagEmpty = _uiState.value.currentBag.isEmpty()

                        if (isPullingPhase && isBagEmpty) {
                            startRound()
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
            selectedIngredient = null
        )
    }

    fun placeIngredient() {
        val currentState = _uiState.value
        val drawnChip = currentState.selectedIngredient

        @Suppress("UNCHECKED_CAST")
        val rule = activeRules[drawnChip!!::class] as? IngredientRule<Ingredient>

        val newState = rule?.execute(currentState, drawnChip)

        if (newState != null) {
            _uiState.value = newState.copy(selectedIngredient = null)
            repository.updatePlayerPosition(
                roomId = roomId,
                playerId = playerId,
                newPosition = newState.currentPosition
            )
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

    private fun initBag(masterBag: Map<String, List<Int>>): List<Ingredient> {
        return masterBag.flatMap { (type, values) ->
            values.map { RuleFactory.createIngredient(type, it) }
        }.shuffled()
    }



}