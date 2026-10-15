package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.MushroomBank
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.PlusMushroom
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import hu.bme.aut.android.quacks.data.gamemodel.popup.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.popup.DisplayChoice
import kotlin.math.min

class MushroomRuleSet2 : IngredientRule<Mushroom> {

    override fun execute(currentState: LocalGameState, ingredient: Mushroom): LocalGameState {
        val choices = mutableListOf<DisplayChoice<LocalGameState>>(
            DisplayChoice(
                content = ChoiceContent.Text("Place the mushroom"),
                onClick = { latestState ->
                    val totalMove = ingredient.value * latestState.multiplier
                    val maxIndex = latestState.cauldron.lastIndex
                    val newPosition = min(latestState.currentPosition + totalMove, maxIndex)

                    val newCauldron = latestState.cauldron.mapIndexed { index, field ->
                        if (index == newPosition) {
                            field.copy(ingredient = ingredient)
                        } else {
                            field
                        }
                    }
                    latestState.copy(
                        currentPosition = newPosition,
                        cauldron = newCauldron,
                    )
                }),
            DisplayChoice(
                content = ChoiceContent.Text("Set aside for later use"),
                onClick = { latestState ->
                    val plusMushroom = PlusMushroom(
                        ingredient = ingredient,
                        choices = listOf(
                            DisplayChoice(
                                content = ChoiceContent.Icon(iconId = R.drawable.ingredient_mushroom, value = ingredient.value),
                                onClick = { mushroomState ->
                                    val totalMove = ingredient.value * mushroomState.multiplier
                                    val maxIndex = mushroomState.cauldron.lastIndex
                                    val newPosition = min(mushroomState.currentPosition + totalMove, maxIndex)

                                    val newCauldron = mushroomState.cauldron.mapIndexed { index, field ->
                                        if (index == newPosition) {
                                            field.copy(ingredient = ingredient)
                                        } else {
                                            field
                                        }
                                    }

                                    val mushroomBank = mushroomState.mushroomBank
                                    val thisMushroom = mushroomBank.mushroomsInTheBank.find { it.ingredient == ingredient }

                                    mushroomState.copy(
                                        currentPosition = newPosition,
                                        cauldron = newCauldron,
                                        mushroomBank = mushroomBank.copy(mushroomsInTheBank = mushroomBank.mushroomsInTheBank - thisMushroom!!)
                                    )

                                }
                            ),
                            DisplayChoice(
                                content = ChoiceContent.Text("Keep the mushroom"),
                                onClick = { mushroomState ->
                                    val mushroomBank = mushroomState.mushroomBank
                                    val thisMushroom = mushroomBank.mushroomsInTheBank.find { it.ingredient == ingredient }
                                    mushroomState.copy(
                                        mushroomBank = mushroomBank.copy(mushroomsInTheBank = mushroomBank.mushroomsInTheBank - thisMushroom!!, mushroomsKeptInTheBank = mushroomState.mushroomBank.mushroomsKeptInTheBank + thisMushroom!!)
                                    )
                                }
                            ),
                        )
                    )
                    val mushroomBank = latestState.mushroomBank

                    latestState.copy(
                        mushroomBank = mushroomBank.copy(mushroomsInTheBank = mushroomBank.mushroomsInTheBank + plusMushroom)
                    )
                }),

        )

        return currentState.copy(
            pendingChoices = choices
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(
            name = "mushroom", set = "SET_2", shoppingItems = listOf(
                ShopItem(ingredient = Mushroom(value = 1), cost = 4),
                ShopItem(ingredient = Mushroom(value = 2), cost = 8),
                ShopItem(ingredient = Mushroom(value = 4), cost = 14)
            )
        )
    }
}