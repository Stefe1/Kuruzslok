package hu.bme.aut.android.quacks.data.gamemodel.phases.shopping

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient

data class ShopItem(
    val ingredient: Ingredient,
    val cost: Int
)