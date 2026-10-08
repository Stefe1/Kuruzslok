package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class MushroomRuleSet4 : IngredientRule<Mushroom> {

    override fun execute(currentState: LocalGameState, ingredient: Mushroom): LocalGameState {
        val totalMove = ingredient.value * currentState.multiplier
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + totalMove, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) {
                field.copy(ingredient = ingredient)
            } else {
                field
            }
        }
        val optionalRules = currentState.optionalVariables + ("ADDITIONAL_WHITE_MOVES" to 1)

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            optionalVariables = optionalRules
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "mushroom", set = "SET_4", shoppingItems = listOf(
                ShopItem(ingredient = Mushroom(value = 1), cost = 7),
                ShopItem(ingredient = Mushroom(value = 2), cost = 11),
                ShopItem(ingredient = Mushroom(value = 4), cost = 17)
            )
        )
    }
}