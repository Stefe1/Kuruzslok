package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient

data class Field(
    var ingredient: Ingredient? = null,
    val hasRuby: Boolean,
    val score: Int,
    val victoryPoint: Int
)