package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ButterflyRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.GhostRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.MandrakeRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingState
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

class ShopScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val gameState: LocalGameState,
    private val roomId: String,
) : ViewModel() {

    private var roomObserverJob: Job? = null

    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val _uiState = MutableStateFlow(ShoppingState())
    val uiState = _uiState.asStateFlow()

    private var initialized = false

    init {
        roomObserverJob = viewModelScope.launch {
            repository.observeRoom(roomId).collect { room ->
                if (room != null) {


                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        if (activeRules.isEmpty()){
                            activeRules = RuleFactory.buildRules(room.gameConfig)

                            generateShopInventory(room.round)
                            _uiState.update {
                                it.copy(budget = gameState.cauldron[gameState.currentPosition].score)
                            }

                            if (myPlayerData.evalRoute == "VICTORY" && !_uiState.value.isReady){
                                changePlayerToReady()
                            }

                            initialized = true
                        }

                        val isEveryoneReady = room.players.values.all { it.ready }
                        _uiState.update { it.copy(isReady = myPlayerData.ready) }

                        if (isEveryoneReady && room.hostId == playerId && room.status == "SHOP") {
                            roomObserverJob?.cancel()
                            room.players.forEach { string, _ ->
                                repository.updatePlayerStatus(roomId, string, false)
                            }
                            repository.updateRoomStatus(roomId, "VICTORY")
                        }
                    }
                }
            }
        }
    }

    fun increaseListIndex(){
        _uiState.update { currentState ->
            val newIndex = if (currentState.uiIndex < currentState.shopInventory.size - 1) currentState.uiIndex + 1 else 0
            currentState.copy(uiIndex = newIndex, uiVarietyIndex = 0)
        }
    }

    fun decreaseListIndex(){
        _uiState.update { currentState ->
            val newIndex = if (currentState.uiIndex > 0) currentState.uiIndex - 1 else currentState.shopInventory.size - 1
            currentState.copy(uiIndex = newIndex, uiVarietyIndex = 0)
        }
    }

    fun increaseVarietyIndex(){
        _uiState.update { currentState ->
            val currentList = currentState.shopInventory[currentState.uiIndex].shoppingItems
            val newVarietyIndex = if (currentState.uiVarietyIndex < currentList.size - 1) currentState.uiVarietyIndex + 1 else 0
            currentState.copy(uiVarietyIndex = newVarietyIndex)
        }
    }

    fun decreaseVarietyIndex(){
        _uiState.update { currentState ->
            val currentList = currentState.shopInventory[currentState.uiIndex].shoppingItems
            val newVarietyIndex = if (currentState.uiVarietyIndex > 0) currentState.uiVarietyIndex - 1 else currentList.size - 1
            currentState.copy(uiVarietyIndex = newVarietyIndex)
        }
    }

    private fun generateShopInventory(round: Int) {
        val allItems = mutableListOf<ShoppingList>()

        activeRules.values.forEach { rule ->
            if ((isMandrake(rule) && round>=2) || (isGhost(rule) && round>=3) || (!isMandrake(rule)&&!isGhost(rule)&& rule !is WhiteSet1Rule)){
                allItems.add(rule.getShopItems())
            }
        }

        _uiState.update { it.copy(shopInventory = allItems) }
    }

    private fun isMandrake(rule: IngredientRule<out Ingredient>): Boolean{

        return rule is MandrakeRuleSet1
    }

    private fun isGhost(rule: IngredientRule<out Ingredient>): Boolean{

        return rule is GhostRuleSet1
    }

    fun changePlayerToReady(){
        _uiState.update { it.copy(isReady = true) }
        repository.updatePlayerStatus(roomId, playerId, true)
    }

    fun purchaseIngredient() {
        val currentState = _uiState.value
        val shopItem = currentState.shopInventory[currentState.uiIndex].shoppingItems[currentState.uiVarietyIndex]


        val newIngredientEntity = IngredientEntity(
            type = shopItem.ingredient::class.simpleName ?: "",
            value = shopItem.ingredient.value
        )

        _uiState.update {it.copy(budget = it.budget - shopItem.cost)}

        repository.addIngredientToMasterBag(roomId, playerId, newIngredientEntity)

    }


}