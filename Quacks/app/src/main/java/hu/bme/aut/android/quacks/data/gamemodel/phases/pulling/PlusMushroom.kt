package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.popup.DisplayChoice

data class PlusMushroom(
    val ingredient: Ingredient,
    val choices: List<DisplayChoice<LocalGameState>>
)