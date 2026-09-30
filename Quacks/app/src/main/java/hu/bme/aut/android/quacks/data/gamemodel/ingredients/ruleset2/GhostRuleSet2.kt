package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2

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

class GhostRuleSet2 : EvaluateRule<Ghost> {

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

        var butterfliesToAdd = 0
        var spidersToAdd = 0
        var skullsToAdd = 0
        var mandrakesToAdd = 0

        when {
            ghostCount >= 3 -> {
                mandrakesToAdd = 1
                scoreToAdd = 6
                dropletToAdd = 2
                rubiesToAdd = 1
            }
            ghostCount == 2 -> {
                spidersToAdd = 1
                skullsToAdd = 1
                scoreToAdd = 3
                dropletToAdd = 1
            }
            ghostCount == 1 -> {
                butterfliesToAdd = 1
                scoreToAdd = 1
                rubiesToAdd = 1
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

        if (butterfliesToAdd > 0){
            for (num in 1..butterfliesToAdd){
                val butterflyEntity = IngredientEntity("Butterfly", value = 1)
                repository.addIngredientToMasterBag(roomId, playerId, butterflyEntity)
            }
        }
        if (spidersToAdd > 0){
            for (num in 1..spidersToAdd){
                val spiderEntity = IngredientEntity("Spider", value = 1)
                repository.addIngredientToMasterBag(roomId, playerId, spiderEntity)
            }
        }
        if (skullsToAdd > 0){
            for (num in 1..skullsToAdd){
                val skullEntity = IngredientEntity("Skull", value = 2)
                repository.addIngredientToMasterBag(roomId, playerId, skullEntity)
            }
        }
        if (mandrakesToAdd > 0){
            for (num in 1..mandrakesToAdd){
                val mandrakeEntity = IngredientEntity("Mandrake", value = 4)
                repository.addIngredientToMasterBag(roomId, playerId, mandrakeEntity)
            }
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
        if (butterfliesToAdd > 0) newRewards.add(
            EvaluationReward(
                count = butterfliesToAdd,
                iconId = R.drawable.ingredient_butterfly,
                ingredientValue = 1
            )
        )
        if (spidersToAdd > 0)newRewards.add(
            EvaluationReward(
                count = spidersToAdd,
                iconId = R.drawable.ingredient_spider,
                ingredientValue = 1
            )
        )
        if (skullsToAdd > 0)newRewards.add(
            EvaluationReward(
                count = skullsToAdd,
                iconId = R.drawable.ingredient_skull,
                ingredientValue = 2
            )
        )
        if (mandrakesToAdd > 0)newRewards.add(
            EvaluationReward(
                count = mandrakesToAdd,
                iconId = R.drawable.ingredient_mandrake,
                ingredientValue = 4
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