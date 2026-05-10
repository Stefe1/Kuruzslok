package hu.bme.aut.android.quacks.data.ingredients

import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import kotlin.math.min


class MushroomSet1Rule : IngredientRule<Mushroom> {

    override fun execute(currentState: LocalGameState, ingredient: Mushroom): LocalGameState {

        val pumpkinCount = currentState.cauldron.count { it.ingredient is Pumpkin }

        val additional = if (pumpkinCount >= 3) 2 else if (pumpkinCount >= 1) 1 else 0
        val totalMove = ingredient.value + additional

        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value, maxIndex)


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
}

