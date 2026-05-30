package hu.bme.aut.android.quacks.data.gamemodel.phases.shopping

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom

data class ShoppingState(
    val isReady: Boolean = false,
    val shopInventory: List<ShoppingList> = listOf(
        ShoppingList(
            name = "mushroom",
            set = "SET_1",
            shoppingItems = listOf(ShopItem(ingredient = Mushroom(value = 1), cost = 6))
        )
    ),
    val uiIndex: Int = 0,
    val uiVarietyIndex: Int = 0,
    val budget: Int = 0
)
