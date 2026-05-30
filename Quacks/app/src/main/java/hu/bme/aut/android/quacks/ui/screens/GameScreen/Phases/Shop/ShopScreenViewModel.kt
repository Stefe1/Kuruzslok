package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.RuleFactory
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


    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val _shopInventory = MutableStateFlow(listOf(ShoppingList(name = "mushroom", set = "SET_1", shoppingItems = listOf(ShopItem(ingredient = Mushroom(
        value = 1
    ), cost = 6)))))
    val shopInventory = _shopInventory.asStateFlow()

    private val _uiIndex = MutableStateFlow(0)
    val uiIndex = _uiIndex.asStateFlow()

    private val _uiVarietyIndex = MutableStateFlow(0)
    val uiVarietyIndex = _uiVarietyIndex.asStateFlow()

    init {
        viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    if (activeRules.isEmpty()){
                        activeRules = RuleFactory.buildRules(room.gameConfig)

                        // AMINT MEGVANNAK A SZABÁLYOK, LEGENERÁLJUK A BOLTOT!
                        generateShopInventory()
                    }
                    val myPlayerData = room.players[playerId]
                    if (myPlayerData != null) {
                        isReady.update { myPlayerData.ready }

                        val isEveryoneReady = room.players.values.all { it.ready }

                        if (isEveryoneReady && room.hostId==playerId&&room.status=="SHOP") {

                            room.players.forEach { string, data ->  repository.updatePlayerStatus(roomId, string, false)}

                            repository.updateRoomStatus(roomId, "PULLING")
                            repository.increaseRoundCount(roomId, playerId,room.round+1)

                        }

                    }
                }
            }
        }
    }

    fun increaseListIndex(){
        _uiIndex.update { if (it < _shopInventory.value.size-1) it + 1 else 0 }
        _uiVarietyIndex.update { 0 }
    }
    fun decreaseListIndex(){
        _uiIndex.update { if (it > 0) it - 1 else _shopInventory.value.size-1 }
        _uiVarietyIndex.update { 0 }
    }

    fun increaseVarietyIndex(){
        _uiVarietyIndex.update { if (it < _shopInventory.value[_uiIndex.value].shoppingItems.size-1) it + 1 else 0 }
    }
    fun decreaseVarietyIndex(){
        _uiVarietyIndex.update { if (it > 0) it - 1 else _shopInventory.value[_uiIndex.value].shoppingItems.size-1 }
    }

    private fun generateShopInventory() {
        val allItems = mutableListOf<ShoppingList>()

        activeRules.values.forEach { rule ->
            if (rule !is WhiteSet1Rule){
                allItems.add(rule.getShopItems())
            }
        }

        // Frissítjük a UI-t!
        _shopInventory.value = allItems
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }


}