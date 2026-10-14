package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.IconFactory
import kotlin.math.min

class SpiderRuleSet4 : EvaluateRule<Spider> {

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

        val occupiedIngredients = state.cauldron.mapNotNull { it.ingredient }
        val lastTwoIngredients = occupiedIngredients.takeLast(2)

        val spiderFields = lastTwoIngredients.filterIsInstance<Spider>()

        var rewards = mutableListOf<EvaluationReward>()
        var rewardsChoices = mutableListOf<List<DisplayChoice<RewardsState>>>()
        for (i in 0..<spiderFields.size) {
            if (i + 1 <= (allPlayers[playerId]?.rubies ?: 0)){
                rewardsChoices.add(
                    listOf<DisplayChoice<RewardsState>>(
                        DisplayChoice<RewardsState>(
                            content = ChoiceContent.ResourceExchange(firstIconId = R.drawable.rubint_nagy,
                            secondIconId = R.drawable.rewards_starting_position),
                            onClick = { latestState ->
                                repository.addStartingPosition(roomId, playerId, 1)
                                repository.addRubies(roomId, playerId, -1)
                                latestState.copy(spiderRewards = latestState.spiderRewards + listOf(EvaluationReward(count = 1, iconId = R.drawable.rewards_starting_position)),
                                    pendingChoices = latestState.pendingChoices?.drop(1))
                            }
                        ),
                        DisplayChoice<RewardsState>(
                            content = ChoiceContent.Text("Don't move your starting droplet"),
                            onClick = { latestState ->
                                latestState.copy(
                                    pendingChoices = latestState.pendingChoices?.drop(1))
                            }
                        )

                ))
            }
        }


        return currentRewards.copy(pendingChoices = currentRewards.pendingChoices?.plus(rewardsChoices) ?: rewardsChoices, spiderRewards = rewards)
    }


    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "spider", set = "SET_4", shoppingItems = listOf(
                ShopItem(ingredient = Spider(value = 1), cost = 4),
                ShopItem(ingredient = Spider(value = 2), cost = 8),
                ShopItem(ingredient = Spider(value = 4), cost = 14)
            )
        )
    }

}