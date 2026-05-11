package hu.bme.aut.android.quacks.data.ingredients

import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import kotlin.math.min

class MandrakeSet1 : IngredientRule<Mandrake> {
    override fun execute(currentState: LocalGameState, ingredient: Mandrake): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value, maxIndex)

        val newWhitePoints = currentState.whitePoints + ingredient.value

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
            exploded = newWhitePoints >= 7
        )
    }
}