package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.IconFactory
import kotlin.math.min

class SkullRuleSet2 : IngredientRule<Skull> {
    override fun execute(currentState: LocalGameState, ingredient: Skull): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }
        val protectionValue=ingredient.value

        val optionalVariables = currentState.optionalVariables + ("PROTECTION" to protectionValue)

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            optionalVariables = optionalVariables

        )
    }



    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "skull", set = "SET_2", shoppingItems = listOf(
                ShopItem(ingredient = Skull(value = 1), cost = 5),
                ShopItem(ingredient = Skull(value = 2), cost = 10),
                ShopItem(ingredient = Skull(value = 4), cost = 19)
            )
        )
    }
}