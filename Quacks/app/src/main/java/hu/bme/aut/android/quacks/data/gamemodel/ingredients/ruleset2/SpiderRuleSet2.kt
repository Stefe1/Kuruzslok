package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class SpiderRuleSet2 : EvaluateRule<Spider> {

    override fun execute(currentState: LocalGameState, ingredient: Spider): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        // ÚJ LOGIKA: Csak akkor adjuk hozzá, ha még nincs benne Pók!
        val alreadyHasSpider = currentState.evalFunctions.any { it is Spider }
        val newEvalFunctions = if (alreadyHasSpider) {
            currentState.evalFunctions
        } else {
            currentState.evalFunctions + ingredient
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            evalFunctions = newEvalFunctions // Itt garantáltan maximum 1 pók lesz
        )
    }

    override fun evaluateAtEnd(
        state: LocalGameState,
        ingredient: Spider,
        repository: GameRepository,
        roomId: String,
        playerId: String,
        allPlayers: Map<String, PlayerData>,
        currentRewards: RewardsState
    ): RewardsState {

        val occupiedIngredients = state.cauldron.mapNotNull { it.ingredient }
        val lastTwoIngredients = occupiedIngredients.takeLast(2)

        val qualifyingSpidersCount = lastTwoIngredients.count { it is Spider }

        if (qualifyingSpidersCount > 0) {

            repository.addRubies(roomId, playerId, amountToAdd = qualifyingSpidersCount)


            val newSpiderReward = EvaluationReward(
                count = qualifyingSpidersCount,
                iconId = R.drawable.rubint_nagy
            )


            return currentRewards.copy(
                spiderRewards = currentRewards.spiderRewards + newSpiderReward
            )
        }


        return currentRewards
    }


    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "spider", set = "SET_1", shoppingItems = listOf(
                ShopItem(ingredient = Spider(value = 1), cost = 4),
                ShopItem(ingredient = Spider(value = 2), cost = 8),
                ShopItem(ingredient = Spider(value = 4), cost = 14)
            )
        )
    }

}