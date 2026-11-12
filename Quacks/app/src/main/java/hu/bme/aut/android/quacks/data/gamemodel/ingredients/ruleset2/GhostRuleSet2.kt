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
import hu.bme.aut.android.quacks.data.gamemodel.popup.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.popup.DisplayChoice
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

        val ghostCount = state.cauldron.mapNotNull { it.ingredient }.count { it is Ghost }

        if (ghostCount == 0) return currentRewards
        var rewardsChoices = mutableListOf<List<DisplayChoice<RewardsState>>>()
        var rewardsList = mutableListOf<DisplayChoice<RewardsState>>()
        if (ghostCount >= 1) {
            rewardsList.add(
                DisplayChoice<RewardsState>(
                    content = ChoiceContent.ResourceExchange(R.drawable.ghost_2_exchange_price_1,R.drawable.ghost_2_exchange_reward_1),
                    onClick = { latestState ->
                        repository.addRubies(roomId, playerId, 1)
                        repository.addVictoryPoints(roomId, playerId, 1)
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity(type = "Butterfly", value = 1))
                        repository.removeIngredientFromMasterBag(roomId, playerId, IngredientEntity(type = "Ghost", value = 1))
                        val ghostRewards = listOf(
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.ingredient_butterfly,
                                ingredientValue = 1
                            ),
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.rewards_victory_point
                            ),
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.rubint_nagy
                            )
                        )
                        latestState.copy(
                            pendingChoices = latestState.pendingChoices?.drop(1),
                            ghostRewards = latestState.ghostRewards + ghostRewards
                        )

                    }
                )
            )
        }
        if (ghostCount >= 2) {
            rewardsList.add(
                DisplayChoice<RewardsState>(
                    content = ChoiceContent.ResourceExchange(R.drawable.ghost_2_exchange_price_2,R.drawable.ghost_2_exchange_reward_2),
                    onClick = { latestState ->
                        repository.addStartingPosition(roomId, playerId, 1)
                        repository.addVictoryPoints(roomId, playerId, 3)
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity(type = "Spider", value = 1))
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity(type = "Skull", value = 2))
                        for (i in 1..2){
                            repository.removeIngredientFromMasterBag(roomId, playerId, IngredientEntity(type = "Ghost", value = 1))
                        }
                        val ghostRewards = listOf(
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.ingredient_spider,
                                ingredientValue = 1
                            ),
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.ingredient_skull,
                                ingredientValue = 2
                            ),
                            EvaluationReward(
                                count = 3,
                                iconId = R.drawable.rewards_victory_point
                            ),
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.rewards_starting_position
                            )
                        )
                        latestState.copy(
                            pendingChoices = latestState.pendingChoices?.drop(1),
                            ghostRewards = latestState.ghostRewards + ghostRewards
                        )

                    }
                )
            )
        }
        if (ghostCount >= 3) {
            rewardsList.add(
                DisplayChoice<RewardsState>(
                    content = ChoiceContent.ResourceExchange(R.drawable.ghost_2_exchange_price_3,R.drawable.ghost_2_exchange_reward_3),
                    onClick = { latestState ->
                        repository.addStartingPosition(roomId, playerId, 2)
                        repository.addVictoryPoints(roomId, playerId, 6)
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity(type = "Mandrake", value = 4))
                        repository.addRubies(roomId, playerId, 1)
                        for (i in 1..3){
                            repository.removeIngredientFromMasterBag(roomId, playerId, IngredientEntity(type = "Ghost", value = 1))
                        }
                        val ghostRewards = listOf(
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.ingredient_mandrake,
                                ingredientValue = 4
                            ),
                            EvaluationReward(
                                count = 6,
                                iconId = R.drawable.rewards_victory_point
                            ),
                            EvaluationReward(
                                count = 1,
                                iconId = R.drawable.rubint_nagy
                            ),
                            EvaluationReward(
                                count = 2,
                                iconId = R.drawable.rewards_starting_position
                            )
                        )
                        latestState.copy(
                            pendingChoices = latestState.pendingChoices?.drop(1),
                            ghostRewards = latestState.ghostRewards + ghostRewards
                        )

                    }
                )
            )
        }
        rewardsList.add(
            DisplayChoice<RewardsState>(
                content = ChoiceContent.Text("Keep ghosts"),
                onClick = { latestState ->
                    latestState.copy(
                        pendingChoices = latestState.pendingChoices?.drop(1)
                    )
                }
            )
        )
        rewardsChoices.add(rewardsList)
        return currentRewards.copy(
            pendingChoices = if (rewardsList.isEmpty()) null else currentRewards.pendingChoices?.plus(rewardsChoices) ?: rewardsChoices
        )
    }
    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "ghost", set = 2, shoppingItems = listOf(
                ShopItem(ingredient = Ghost(value = 1), cost = 12)
            )
        )
    }

}