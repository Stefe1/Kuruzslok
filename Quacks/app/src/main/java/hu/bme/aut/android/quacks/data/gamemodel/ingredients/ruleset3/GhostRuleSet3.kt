package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class GhostRuleSet3 : EvaluateRule<Ghost> {

    override fun execute(currentState: LocalGameState, ingredient: Ghost): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        val alreadyHasGhost = currentState.evalFunctions.any { it is Ghost }
        val newEvalFunctions = if (alreadyHasGhost) currentState.evalFunctions else currentState.evalFunctions + ingredient

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            evalFunctions = newEvalFunctions
        )
    }

    override fun evaluateAtEnd(
        state: LocalGameState,
        ingredient: Ghost,
        repository: GameRepository,
        roomId: String,
        playerId: String,
        allPlayers: Map<String, PlayerData>,
        currentRewards: RewardsState
    ): RewardsState {

        val ghostFields = state.cauldron.filter { it.ingredient is Ghost }

        var scoreToAdd = 0
        val newRewards = mutableListOf<EvaluationReward>()

        ghostFields.forEach { field->
            if (field.score>=30){
                scoreToAdd+= 3
            }
            else if (field.score>=20){
                scoreToAdd+=2
            }
            else if (field.score>=10){
                scoreToAdd+=1
            }
        }

        if (scoreToAdd == 0) return currentRewards

        newRewards.add(
            EvaluationReward(
                count = scoreToAdd,
                iconId = R.drawable.rewards_victory_point
            )
        )

        repository.addVictoryPoints(roomId, playerId, scoreToAdd)

        return currentRewards.copy(
            ghostRewards = currentRewards.ghostRewards + newRewards
        )
    }
    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "ghost", set = "SET_3", shoppingItems = listOf(
                ShopItem(ingredient = Ghost(value = 1), cost = 10)
            )
        )
    }

}