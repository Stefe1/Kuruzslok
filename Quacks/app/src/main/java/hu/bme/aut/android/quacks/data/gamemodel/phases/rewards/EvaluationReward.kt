package hu.bme.aut.android.quacks.data.gamemodel.phases.rewards

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient

data class EvaluationReward(
    val count: Int,
    val iconId: Int,
    val ingredientValue: Int = 0,
)
