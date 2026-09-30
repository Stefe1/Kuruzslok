package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.R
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

class GhostRuleSet1 : EvaluateRule<Ghost> {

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
            evalFunctions = newEvalFunctions,
            multiplier = 1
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

        val ghostCount = state.cauldron.mapNotNull { it.ingredient }.count { it is Ghost }

        if (ghostCount == 0) return currentRewards

        var scoreToAdd = 0
        var rubiesToAdd = 0
        var dropletToAdd = 0

        when {
            ghostCount >= 3 -> {
                scoreToAdd = 1
                dropletToAdd = 1 // Csepp előre léptetése
            }
            ghostCount == 2 -> {
                scoreToAdd = 1
                rubiesToAdd = 1
            }
            ghostCount == 1 -> {
                scoreToAdd = 1
            }
        }

        if (scoreToAdd > 0) {
            repository.addVictoryPoints(roomId, playerId, scoreToAdd)
        }
        if (rubiesToAdd > 0) {
            repository.addRubies(roomId, playerId, rubiesToAdd)
        }
        if (dropletToAdd > 0) {
            repository.addStartingPosition(roomId, playerId, dropletToAdd)
        }

        val newRewards = mutableListOf<EvaluationReward>()

        if (scoreToAdd > 0) newRewards.add(
            EvaluationReward(
                count = scoreToAdd,
                iconId = R.drawable.rewards_victory_point
            )
        )
        if (rubiesToAdd > 0) newRewards.add(
            EvaluationReward(
                count = rubiesToAdd,
                iconId = R.drawable.rubint_nagy
            )
        )
        if (dropletToAdd > 0) newRewards.add(
            EvaluationReward(
                count = dropletToAdd,
                iconId = R.drawable.rewards_starting_position
            )
        )

        return currentRewards.copy(
            ghostRewards = currentRewards.ghostRewards + newRewards
        )
    }
    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "ghost", set = "SET_1", shoppingItems = listOf(
                ShopItem(ingredient = Ghost(value = 1), cost = 9)
            )
        )
    }

}