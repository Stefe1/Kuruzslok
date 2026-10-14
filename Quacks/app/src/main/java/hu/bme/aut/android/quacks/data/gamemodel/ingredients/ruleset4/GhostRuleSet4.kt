package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4

import androidx.room.util.copy
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.IconFactory
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlin.math.min

class GhostRuleSet4 : EvaluateRule<Ghost> {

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

        val ghostCount = state.cauldron.filter { it.ingredient is Ghost }.size

        val oneValueFields = state.cauldron.filter {
            it ->
            var ingredient = it.ingredient

            ingredient!=null && ingredient !is Ghost && ingredient !is Butterfly && ingredient !is White && ingredient.value == 1
        }.map { it.ingredient }

        val twoValueFields = state.cauldron.filter {
                it ->
            var ingredient = it.ingredient

            ingredient!=null && ingredient !is Ghost && ingredient !is Butterfly && ingredient !is White && ingredient.value == 2
        }.map { it.ingredient }

        var rewardsChoices = mutableListOf<List<DisplayChoice<RewardsState>>>()
        var rewardsList = mutableListOf<DisplayChoice<RewardsState>>()
        if (ghostCount >= 1) {
            oneValueFields.forEach { ingredient->
                rewardsList.add(DisplayChoice(
                    content = ChoiceContent.Exchange(iconId = IconFactory.buildIconId(ingredient!!), fromValue = ingredient.value, toValue = 2 ),
                    onClick = { latestState ->
                        repository.removeIngredientFromMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, ingredient.value))
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, 2 ))
                        latestState.copy(
                            ghostRewards = latestState.ghostRewards + EvaluationReward(count = 1, iconId = IconFactory.buildIconId(ingredient), ingredientValue = 2),
                            pendingChoices = latestState.pendingChoices?.drop(1),
                        )

                    }
                )
                )
            }
        }
        if (ghostCount >= 2){
            twoValueFields.forEach { ingredient->
                rewardsList.add(DisplayChoice(
                    content = ChoiceContent.Exchange(iconId = IconFactory.buildIconId(ingredient!!), fromValue = ingredient.value, toValue = 4 ),
                    onClick = { latestState ->
                        repository.removeIngredientFromMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, ingredient.value))
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, 4 ))
                        latestState.copy(
                            ghostRewards = latestState.ghostRewards + EvaluationReward(count = 1, iconId = IconFactory.buildIconId(ingredient), ingredientValue = 4),
                            pendingChoices = latestState.pendingChoices?.drop(1),
                        )

                    }
                )
                )
            }
        }
        if (ghostCount >= 3){
            oneValueFields.forEach { ingredient->
                rewardsList.add(DisplayChoice(
                    content = ChoiceContent.Exchange(iconId = IconFactory.buildIconId(ingredient!!), fromValue = ingredient.value, toValue = 4 ),
                    onClick = { latestState ->
                        repository.removeIngredientFromMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, ingredient.value))
                        repository.addIngredientToMasterBag(roomId, playerId, IngredientConverter.createIngredientEntity(ingredient, 4 ))
                        latestState.copy(
                            ghostRewards = latestState.ghostRewards + EvaluationReward(count = 1, iconId = IconFactory.buildIconId(ingredient), ingredientValue = 4),
                            pendingChoices = latestState.pendingChoices?.drop(1),
                        )

                    }
                )
                )
            }
        }
        rewardsChoices.add(rewardsList)
        return currentRewards.copy(
            pendingChoices = if (rewardsList.isEmpty()) null else currentRewards.pendingChoices?.plus(rewardsChoices) ?: rewardsChoices
        )
    }
    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "ghost", set = "SET_4", shoppingItems = listOf(
                ShopItem(ingredient = Ghost(value = 1), cost = 11)
            )
        )
    }

}