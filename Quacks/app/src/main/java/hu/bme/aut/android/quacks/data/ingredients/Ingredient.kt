package hu.bme.aut.android.quacks.data.ingredients

import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState


sealed interface Ingredient { val value: Int }
data class White(override val value: Int) : Ingredient
data class Pumpkin(override val value: Int) : Ingredient
data class Mushroom(override val value: Int) : Ingredient
data class Skull(override val value: Int) : Ingredient

data class Spider(override val value: Int) : Ingredient

data class Butterfly(override val value: Int) : Ingredient

data class Ghost(override val value: Int) : Ingredient

data class Mandrake(override val value: Int) : Ingredient

// A Szabály Interfész
interface IngredientRule<T : Ingredient> {
    fun execute(currentState: LocalGameState, ingredient: T): LocalGameState
}