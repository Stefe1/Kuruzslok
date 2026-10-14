package hu.bme.aut.android.quacks.converters

import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White

object IngredientConverter{
    fun createIngredient(type: String, value: Int): Ingredient {
        return when (type) {
            "White" -> White(value)
            "Pumpkin" -> Pumpkin(value)
            "Mushroom" -> Mushroom(value)
            "Skull" -> Skull(value)
            "Spider" -> Spider(value)
            "Butterfly" -> Butterfly(value)
            "Ghost" -> Ghost(value)
            "Mandrake" -> Mandrake(value)

            else -> White(1)
        }
    }

    fun createIngredientEntity(ingredient: Ingredient, value: Int): IngredientEntity {
        val type = when(ingredient){
            is Pumpkin -> "Pumpkin"
            is Mushroom -> "Mushroom"
            is Skull -> "Skull"
            is Spider -> "Spider"
            is Butterfly -> "Butterfly"
            is Ghost -> "Ghost"
            is Mandrake -> "Mandrake"
            else -> "White"
        }
        return IngredientEntity(type, value)

    }
}