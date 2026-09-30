package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min


class MushroomRuleSet1 : IngredientRule<Mushroom> {

    override fun execute(currentState: LocalGameState, ingredient: Mushroom): LocalGameState {

        val pumpkinCount = currentState.cauldron.count { it.ingredient is Pumpkin }

        val additional = if (pumpkinCount >= 3) 2 else if (pumpkinCount >= 1) 1 else 0
        val totalMove = ingredient.value * currentState.multiplier + additional

        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + totalMove, maxIndex)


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
            multiplier = 1
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "mushroom", set = "SET_1", shoppingItems = listOf(
            ShopItem(ingredient = Mushroom(value = 1), cost = 6),
            ShopItem(ingredient = Mushroom(value = 2), cost = 10),
            ShopItem(ingredient = Mushroom(value = 4), cost = 16)
        ))
    }
}

