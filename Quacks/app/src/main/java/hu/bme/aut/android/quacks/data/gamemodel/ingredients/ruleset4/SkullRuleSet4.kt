package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class SkullRuleSet4 : IngredientRule<Skull> {
    override fun execute(currentState: LocalGameState, ingredient: Skull): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }
        val hasRubies = currentState.cauldron[newPosition].hasRuby

        val currentVictoryPoints = currentState.optionalVariables["VICTORY"] ?: 0
        val newOptionalVariables = currentState.optionalVariables + ("VICTORY" to currentVictoryPoints + if (hasRubies) ingredient.value else 0)

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            optionalVariables = newOptionalVariables
        )
    }



    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "skull", set = "SET_4", shoppingItems = listOf(
                ShopItem(ingredient = Skull(value = 1), cost = 5),
                ShopItem(ingredient = Skull(value = 2), cost = 10),
                ShopItem(ingredient = Skull(value = 4), cost = 19)
            )
        )
    }
}