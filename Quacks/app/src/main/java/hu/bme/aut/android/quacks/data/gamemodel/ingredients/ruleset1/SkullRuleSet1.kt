package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.factory.IconFactory
import kotlin.math.min

class SkullSet1Rule : IngredientRule<Skull> {
    override fun execute(currentState: LocalGameState, ingredient: Skull): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value * currentState.multiplier, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        val drawnIngredients = currentState.currentBag.take(ingredient.value)
        val remainingBag = currentState.currentBag.drop(ingredient.value)

        if (drawnIngredients.isEmpty()) {
            return currentState.copy(currentPosition = newPosition, cauldron = newCauldron)
        }
        val choices = mutableListOf<DisplayChoice<LocalGameState>>()

        drawnIngredients.forEach { chosenIngredient ->
            choices.add(
                DisplayChoice(
                    contentType = ContentType.Icon,
                    content = "${IconFactory.buildIconId(chosenIngredient)}",
                    value = chosenIngredient.value,
                    onClick = { latestState ->
                        val unchosen = drawnIngredients.filter { it !== chosenIngredient }

                        val newBag = (latestState.currentBag + unchosen).shuffled()

                        latestState.copy(
                            currentBag = newBag,
                            nextIngredient = chosenIngredient,
                            multiplier = 1
                        )
                    }
                )
            )
        }

        choices.add(
            DisplayChoice(
                contentType = ContentType.String,
                content = "Put them back",
                onClick = { latestState ->
                    val newBag = (latestState.currentBag + drawnIngredients).shuffled()
                    latestState.copy(currentBag = newBag)
                }
            )
        )

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            currentBag = remainingBag,
            pendingChoices = choices
        )
    }



    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "skull", set = "SET_1", shoppingItems = listOf(
            ShopItem(ingredient = Skull(value = 1), cost = 5),
            ShopItem(ingredient = Skull(value = 2), cost = 10),
            ShopItem(ingredient = Skull(value = 4), cost = 19)
        ))
    }
}