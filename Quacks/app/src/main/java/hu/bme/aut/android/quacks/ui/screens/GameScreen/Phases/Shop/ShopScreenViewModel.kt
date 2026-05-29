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
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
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

    private val _uiState = MutableStateFlow(RewardsState())
    val uiState = _uiState.asStateFlow()

    private var activeRules: Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> = emptyMap()

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    private val isReady = MutableStateFlow(false)

    val _uiIsReady = isReady.asStateFlow()

    private val _shopInventory = MutableStateFlow<List<ShopItem>>(emptyList())
    val shopInventory = _shopInventory.asStateFlow()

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

    private fun generateShopInventory() {
        val allItems = mutableListOf<ShopItem>()

        activeRules.values.forEach { rule ->
            allItems.addAll(rule.getShopItems())
        }

        // Frissítjük a UI-t!
        _shopInventory.value = allItems
    }

    fun changePlayerToReady(){
        repository.updatePlayerStatus(roomId, playerId, true)
    }


}