package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class MushroomRuleSet3 : IngredientRule<Mushroom> {

    override fun execute(currentState: LocalGameState, ingredient: Mushroom): LocalGameState {


        val lastIngredient =  currentState.cauldron.findLast { it.ingredient != null }

        val additional = if (lastIngredient?.ingredient is White) lastIngredient.ingredient?.value ?: 0 else 0
        val totalMove = ingredient.value * currentState.multiplier + additional

        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + totalMove, maxIndex)


        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) {
                field.copy(ingredient = ingredient)
            } else {
                field
            }
        }

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "mushroom", set = "SET_3", shoppingItems = listOf(
                ShopItem(ingredient = Mushroom(value = 1), cost = 5),
                ShopItem(ingredient = Mushroom(value = 2), cost = 9),
                ShopItem(ingredient = Mushroom(value = 4), cost = 15)
            )
        )
    }
}