package hu.bme.aut.android.quacks.data.gamemodel.ingredients

import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList


sealed interface Ingredient { val value: Int }
data class White(override val value: Int) : Ingredient
data class Pumpkin(override val value: Int) : Ingredient
data class Mushroom(override val value: Int) : Ingredient
data class Skull(override val value: Int) : Ingredient

data class Spider(override val value: Int) : Ingredient

data class Butterfly(override val value: Int) : Ingredient

data class Ghost(override val value: Int) : Ingredient

data class Mandrake(override val value: Int) : Ingredient

interface IngredientRule<T : Ingredient> {
    fun execute(currentState: LocalGameState, ingredient: T): LocalGameState

    fun getShopItems(): ShoppingList
}


interface EvaluateRule<T : Ingredient> : IngredientRule<T> {
    fun evaluateAtEnd(
        state: LocalGameState,
        ingredient: T,
        repository: GameRepository,
        roomId: String,
        playerId: String,
        allPlayers: Map<String, PlayerData>,
        currentRewards: RewardsState
    ): RewardsState
}

