package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.popup.DisplayChoice

data class MushroomBank(
    val mushroomsInTheBank: List<PlusMushroom> = emptyList(),
    val mushroomsKeptInTheBank: List<PlusMushroom> = emptyList(),
)