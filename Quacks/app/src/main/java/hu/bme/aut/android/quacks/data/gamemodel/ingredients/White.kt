package hu.bme.aut.android.quacks.data.gamemodel.ingredients

import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class WhiteSet1Rule : IngredientRule<White> {
    override fun execute(currentState: LocalGameState, ingredient: White): LocalGameState {
        val additionalMove = if (ingredient.value == 1) currentState.optionalVariables["ADDITIONAL_WHITE_MOVES"] ?: 0 else 0
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier + additionalMove, maxIndex)

        val newWhitePoints = currentState.whitePoints + ingredient.value
        val whiteLimit = currentState.whiteLimit

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) {
                field.copy(ingredient = ingredient) // A célmező új másolata a zsetonnal
            } else {
                field // A többi mező marad érintetlen
            }
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            whitePoints = newWhitePoints,
            exploded = newWhitePoints > whiteLimit
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "spider", set = "SET_1", shoppingItems = listOf())
    }
}