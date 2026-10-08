package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class MandrakeRuleSet3 : IngredientRule<Mandrake> {
    override fun execute(currentState: LocalGameState, ingredient: Mandrake): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        val yellowCount = newCauldron.count { it.ingredient is Mandrake }

        var newWhiteLimit = currentState.whiteLimit

        if (yellowCount==1||yellowCount==3){
            newWhiteLimit +=1
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            whiteLimit = newWhiteLimit
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "mandrake", set = "SET_3", shoppingItems = listOf(
                ShopItem(ingredient = Mandrake(value = 1), cost = 8),
                ShopItem(ingredient = Mandrake(value = 2), cost = 12),
                ShopItem(ingredient = Mandrake(value = 4), cost = 18)
            )
        )
    }
}