package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class MandrakeRuleSet4 : IngredientRule<Mandrake> {
    override fun execute(currentState: LocalGameState, ingredient: Mandrake): LocalGameState {
        val yellowCount = currentState.cauldron.count { it.ingredient is Mandrake }
        val additionalMove = if (yellowCount < 3) yellowCount+1 else 0
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier + additionalMove, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }




        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "mandrake", set = "SET_4", shoppingItems = listOf(
                ShopItem(ingredient = Mandrake(value = 1), cost = 8),
                ShopItem(ingredient = Mandrake(value = 2), cost = 12),
                ShopItem(ingredient = Mandrake(value = 4), cost = 18)
            )
        )
    }
}