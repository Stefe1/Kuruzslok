package hu.bme.aut.android.quacks.data

import hu.bme.aut.android.quacks.data.ingredients.Ingredient

data class Field(
    var ingredient: Ingredient? = null,
    val hasRuby: Boolean,
    val score: Int,
    val victoryPoint: Int
)