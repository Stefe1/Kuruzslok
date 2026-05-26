package hu.bme.aut.android.quacks.factory

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White

object IconFactory {
    fun buildIconId(ingredient: Ingredient): Int {
        return when (ingredient) {
            is White -> R.drawable.ingredient_white
            is Pumpkin -> R.drawable.ingredient_pumpkin
            is Mushroom -> R.drawable.ingredient_mushroom
            is Skull -> R.drawable.ingredient_skull
            is Spider -> R.drawable.ingredient_spider
            is Butterfly -> R.drawable.ingredient_butterfly
            is Ghost -> R.drawable.ingredient_ghost
            is Mandrake -> R.drawable.ingredient_mandrake
        }
    }
}


