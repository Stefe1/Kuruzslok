package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3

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

class SpiderRuleSet3 : EvaluateRule<Spider> {

    override fun execute(currentState: LocalGameState, ingredient: Spider): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        val alreadyHasSpider = currentState.evalFunctions.any { it is Spider }
        val newEvalFunctions = if (alreadyHasSpider) {
            currentState.evalFunctions
        } else {
            currentState.evalFunctions + ingredient
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            evalFunctions = newEvalFunctions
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
        val whitePoints = state.whitePoints
        if (whitePoints == 7) {
            val spiderValues = state.cauldron.filter { it.ingredient is Spider }.sumOf { it.ingredient!!.value }

            val rewards = mutableListOf<EvaluationReward>()
            var newState = state
            val moveableIngredient =newState.cauldron[newState.currentPosition].ingredient
            newState.cauldron[newState.currentPosition].ingredient=null

            val newPosition = min(newState.currentPosition + spiderValues, newState.cauldron.lastIndex)
            val newCauldron = newState.cauldron.mapIndexed { index, field ->
                if (index == newPosition) field.copy(ingredient = moveableIngredient) else field
            }


            return currentRewards.copy( spiderRewards = rewards, localGameState = newState.copy(cauldron = newCauldron, currentPosition = newPosition) )
        }
        else {
            return currentRewards
        }
    }


    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "spider", set = 3, shoppingItems = listOf(
                ShopItem(ingredient = Spider(value = 1), cost = 6),
                ShopItem(ingredient = Spider(value = 2), cost = 11),
                ShopItem(ingredient = Spider(value = 4), cost = 21)
            )
        )
    }

}