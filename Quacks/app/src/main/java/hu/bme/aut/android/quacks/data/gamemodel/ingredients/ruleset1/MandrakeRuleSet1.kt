package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1

import android.R.color.white
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class MandrakeRuleSet1 : IngredientRule<Mandrake> {
    override fun execute(currentState: LocalGameState, ingredient: Mandrake): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val choices = mutableListOf<DisplayChoice<LocalGameState>>()



        if(currentState.cauldron.get(currentState.currentPosition).ingredient is White){
            val whiteIndex = currentState.currentPosition

            choices.add(DisplayChoice(content = ChoiceContent.Text("Put back the last white in the cauldron"), onClick = {
                localGameState ->
                localGameState.copy(whitePoints =localGameState.whitePoints - currentState.cauldron.get(whiteIndex).ingredient!!.value,
                    cauldron = localGameState.cauldron.mapIndexed { index, field ->
                        if (index == whiteIndex) {
                            field.copy(ingredient = null)
                        } else {
                            field
                        }
                    })
            }))
            choices.add(DisplayChoice(content = ChoiceContent.Text("Keep the last white in the cauldron"), onClick = {
                localGameState ->
                localGameState
            }))
        }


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
            pendingChoices = if(choices.isEmpty()) null else choices,
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "mandrake", set = "SET_1", shoppingItems = listOf(
            ShopItem(ingredient = Mandrake(value = 1), cost = 8),
            ShopItem(ingredient = Mandrake(value = 2), cost = 12),
            ShopItem(ingredient = Mandrake(value = 4), cost = 18)
        ))
    }
}