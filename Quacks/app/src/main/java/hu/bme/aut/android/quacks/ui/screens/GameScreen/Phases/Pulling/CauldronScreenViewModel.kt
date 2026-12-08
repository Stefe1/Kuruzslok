package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling

import android.R.attr.data
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.MushroomBank
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.PlayerBoardState
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.PlayerIdentifier
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.factory.BoardFactory.generateEmptyBoard
import hu.bme.aut.android.quacks.factory.RuleFactory
import hu.bme.aut.android.quacks.ui.components.Board
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import kotlin.collections.map
import kotlin.reflect.KClass

class CauldronScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
    private val playerId: String,
    private val onScreenSwitch: (LocalGameState)-> Unit,
    val previousPullState: LocalGameState
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private val _uiState = MutableStateFlow(LocalGameState())
    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()
    val uiState = _uiState.asStateFlow()
    private var isBagInitialized = false

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val players= MutableStateFlow(emptyList<PlayerBoardState>())

    private val _currentPlayer = MutableStateFlow(PlayerBoardState())

    val uiCurrentPlayer = _currentPlayer.asStateFlow()

    private val localPlayer = MutableStateFlow(false)

    val uiLocalPlayer = localPlayer.asStateFlow()

    private var currentPlayerIndex = 0


    init {

        _uiState.update { it.copy(cauldron = generateEmptyBoard()) }

        roomObserverJob = viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {

                    val myPlayerData = room.players[playerId]
                    if (activeRules.isEmpty()){
                        activeRules= RuleFactory.buildRules(room.gameConfig)
                    }
                    if (myPlayerData != null) {
                        players.update { room.players.map { (string, data) -> PlayerBoardState(cauldron = BoardFactory.generateBoardFromUsedCauldron(data.cauldron), startingPosition = data.startingPosition, ratBonus = data.ratBonus, playerIdentifier = PlayerIdentifier(firebaseId = string, name = data.name)) } }
                        if (players.value.isNotEmpty()) {
                            _currentPlayer.update { players.value[currentPlayerIndex] }
                        }

                        _uiState.update { it.copy(remotePlayerData = myPlayerData) }
                        isReady.update { myPlayerData.ready }

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="PULLING") {
                            roomObserverJob?.cancel()
                            room.players.forEach { string, data -> repository.updatePlayerStatus(roomId, string, false)}

                            repository.updateRoomStatus(roomId, "REWARDS")
                        }

                        val isPullingPhase = room.status == "PULLING"

                        if (isPullingPhase && !isBagInitialized) {
                            val actualStartPos = myPlayerData.startingPosition + myPlayerData.ratBonus
                            _uiState.update { currentState ->
                                currentState.copy(
                                    startingPosition = myPlayerData.startingPosition,
                                    ratBonus = myPlayerData.ratBonus,
                                    currentPosition = actualStartPos,
                                    hasFlask = myPlayerData.hasFlask,
                                    mushroomBank = previousPullState.mushroomBank
                                )
                            }
                            currentPlayerIndex = players.value.indexOfFirst { it.playerIdentifier.firebaseId == playerId }
                            _currentPlayer.update { players.value[currentPlayerIndex] }
                            localPlayer.update { players.value[currentPlayerIndex].playerIdentifier.firebaseId == playerId }
                            repository.updatePlayerPosition(
                                roomId = roomId,
                                playerId = playerId,
                                newPosition = actualStartPos
                            )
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

    fun changePlayerToRight(){
        currentPlayerIndex = (currentPlayerIndex + 1) % players.value.size
        _currentPlayer.update { players.value[currentPlayerIndex] }
        localPlayer.update { players.value[currentPlayerIndex].playerIdentifier.firebaseId == playerId }
    }

    fun changePlayerToLeft(){
        currentPlayerIndex = (currentPlayerIndex - 1 + players.value.size) % players.value.size
        _currentPlayer.update { players.value[currentPlayerIndex] }
        localPlayer.update { players.value[currentPlayerIndex].playerIdentifier.firebaseId == playerId }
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
        if (!currentState.hasFlask)
            return
        val drawnChip = currentState.selectedIngredient ?: return

        val newBag = (currentState.currentBag + drawnChip).shuffled()

        _uiState.value = currentState.copy(
            currentBag = newBag,
            selectedIngredient = null,
            hasFlask = false
        )
        repository.updatePlayerFlask(roomId, playerId, false)
    }

    fun changePlayerToReady(){
        _uiState.update { it.copy(finishedPulling = true) }
        checkForMushrooms()
    }

    fun finalizeRound(){
        _uiState.update { it.copy(mushroomBank = MushroomBank(mushroomsInTheBank = it.mushroomBank.mushroomsKeptInTheBank)) }
        onScreenSwitch(_uiState.value)
        val myBlackChips = _uiState.value.cauldron.mapNotNull { it.ingredient }.count { it is Butterfly }
        val rubies = _uiState.value.optionalVariables["RUBIES"] ?: 0
        if (rubies>0){
            repository.addRubies(roomId, playerId, rubies)
        }
        val victoryPoints = _uiState.value.optionalVariables["VICTORY"] ?: 0
        if (victoryPoints>0){
            repository.addVictoryPointsThisRound(roomId, playerId, victoryPoints)
        }

        repository.updateBlackChips(roomId, playerId, myBlackChips)
        repository.updatePlayerStatus(roomId, playerId, true)
    }

    fun placeIngredient(ingredientToPlace: Ingredient? = _uiState.value.selectedIngredient){
        val currentState = _uiState.value

        @Suppress("UNCHECKED_CAST")
        val rule = activeRules[ingredientToPlace!!::class] as? IngredientRule<Ingredient>

        val newState = rule?.execute(currentState, ingredientToPlace)

        if (newState != null) {
            val currentProtection = newState.optionalVariables["PROTECTION"] ?: 0
            var optionalVariables = newState.optionalVariables
            if (currentProtection>0){
                val protectionVal = if (ingredientToPlace is Skull) {
                    currentProtection
                } else {
                    if (currentProtection > 0) currentProtection - 1 else 0
                }
                optionalVariables = optionalVariables + ("PROTECTION" to protectionVal)
            }

            val nextMultiplier = if (currentState.multiplier > 1 && ingredientToPlace !is Mandrake) {
                1
            } else {
                newState.multiplier
            }
            _uiState.value = newState.copy(selectedIngredient = null, optionalVariables = optionalVariables, multiplier = nextMultiplier)

            repository.updatePlayerPosition(
                roomId = roomId,
                playerId = playerId,
                newPosition = newState.currentPosition
            )
            val currentCauldron = newState.cauldron.mapIndexedNotNull { index, field ->
                field.ingredient?.let { ingredient ->
                    FieldEntity(
                        fieldNumber = index,
                        ingredient = IngredientConverter.createIngredientEntity(ingredient, ingredient.value)
                    )
                }
            }
            repository.updatePlayerCauldron(roomId, playerId, currentCauldron)
            val onLastField = newState.cauldron.last().ingredient != null
            if (newState.exploded || newState.currentBag.isEmpty() || onLastField && newState.pendingChoices==null) {
                changePlayerToReady()
            }
        }

    }

    private fun checkForMushrooms(){
        val currentState = _uiState.value
        val mushroomBank = currentState.mushroomBank

        if (mushroomBank.mushroomsInTheBank.isNotEmpty()){
            val mushroom = mushroomBank.mushroomsInTheBank.first()
            _uiState.update { it.copy( pendingChoices = mushroom.choices) }
        }
        else{
            finalizeRound()
        }
    }

    private fun initBag(masterBag: List<IngredientEntity>): List<Ingredient> {
        val bagMutable = masterBag.toMutableList()
        val mushroomsInTheBank = _uiState.value.mushroomBank.mushroomsInTheBank

        mushroomsInTheBank.forEach { plusMushroom ->
            val ingredient = IngredientConverter.createIngredientEntity(plusMushroom.ingredient, plusMushroom.ingredient.value)
            val indexToRemove = bagMutable.indexOfFirst { bagIngredient ->
                bagIngredient.type == ingredient.type && bagIngredient.value == ingredient.value
            }
            if (indexToRemove != -1) {
                bagMutable.removeAt(indexToRemove)
            }
        }
        return bagMutable.map { ingredientEntity ->
            IngredientConverter.createIngredient(ingredientEntity.type, ingredientEntity.value)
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
        }
        else if (_uiState.value.finishedPulling){
            checkForMushrooms()
        }
        else {
            repository.updatePlayerPosition(
                roomId = roomId,
                playerId = playerId,
                newPosition = _uiState.value.currentPosition
            )
        }
    }


}