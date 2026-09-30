package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2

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
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.IconFactory
import kotlin.math.min

class SpiderRuleSet2 : EvaluateRule<Spider> {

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
            evalFunctions = newEvalFunctions,
            multiplier = 1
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
            val spiderValue = spiderFields[i].value
            when(spiderValue){
                1->{
                    rewards.add(EvaluationReward(count = 1, iconId = R.drawable.ingredient_pumpkin, ingredientValue = 1))
                    val pumpkinEntity = IngredientEntity("Pumpkin", value = 1)
                    repository.addIngredientToMasterBag(roomId, playerId, pumpkinEntity)
                }
                2->{
                    rewardsChoices.add(listOf<DisplayChoice<RewardsState>>(
                        DisplayChoice<RewardsState>(
                            contentType = ContentType.Icon,
                            content = "${IconFactory.buildIconId(Skull(value = 1))}",
                            value = 1,
                            onClick = { latestState ->
                                repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity("Skull", value = 1))
                                latestState.copy(
                                    pendingChoices = latestState.pendingChoices?.drop(1),
                                    spiderRewards= latestState.spiderRewards +  EvaluationReward(count = 1 , iconId = R.drawable.ingredient_skull, ingredientValue = 1)
                                )
                            }
                        ),
                        DisplayChoice<RewardsState>(
                            contentType = ContentType.Icon,
                            content = "${IconFactory.buildIconId(Mushroom(value = 1))}",
                            value = 1,
                            onClick = { latestState ->
                                repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity("Mushroom", value = 1))
                                latestState.copy(
                                    pendingChoices = latestState.pendingChoices?.drop(1),
                                    spiderRewards= latestState.spiderRewards +  EvaluationReward(count = 1 , iconId = R.drawable.ingredient_mushroom, ingredientValue = 1)
                                )
                            }
                        )

                    ))


                }
                4->{
                    rewardsChoices.add(listOf<DisplayChoice<RewardsState>>(
                        DisplayChoice<RewardsState>(
                            contentType = ContentType.Icon,
                            content = "${IconFactory.buildIconId(Mandrake(value = 1))}",
                            value = 1,
                            onClick = { latestState ->
                                repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity("Mandrake", value = 1))
                                latestState.copy(
                                    pendingChoices = latestState.pendingChoices?.drop(1),
                                    spiderRewards= latestState.spiderRewards +  EvaluationReward(count = 1 , iconId = R.drawable.ingredient_mandrake, ingredientValue = 1)
                                )
                            }
                        ),
                        DisplayChoice<RewardsState>(
                            contentType = ContentType.Icon,
                            content = "${IconFactory.buildIconId(Ghost(value = 1))}",
                            value = 1,
                            onClick = { latestState ->
                                repository.addIngredientToMasterBag(roomId, playerId, IngredientEntity("Ghost", value = 1))
                                latestState.copy(
                                    pendingChoices = latestState.pendingChoices?.drop(1),
                                    spiderRewards= latestState.spiderRewards +  EvaluationReward(count = 1 , iconId = R.drawable.ingredient_ghost, ingredientValue = 1)
                                )
                            }
                        )

                    ))


                }
            }
        }


        return currentRewards.copy(pendingChoices = rewardsChoices, spiderRewards = rewards)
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