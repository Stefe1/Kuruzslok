package hu.bme.aut.android.quacks.data.gamemodel.ingredients

import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min


class PumpkinSet1Rule : IngredientRule<Pumpkin> {
    override fun execute(currentState: LocalGameState, ingredient: Pumpkin): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)


        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) {
                field.copy(ingredient = ingredient) // A célmező új másolata a zsetonnal
            } else {
                field // A többi mező marad érintetlen
            }
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron
        )
    }



    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "pumpkin", set = "SET_1", shoppingItems = listOf(ShopItem(ingredient = Pumpkin(value = 1), cost = 3)))
    }
}