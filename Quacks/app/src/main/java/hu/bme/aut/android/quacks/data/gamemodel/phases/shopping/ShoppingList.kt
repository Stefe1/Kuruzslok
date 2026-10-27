package hu.bme.aut.android.quacks.data.gamemodel.phases.shopping

data class ShoppingList(
    val name: String,
    val set: Int,
    val shoppingItems: List<ShopItem>
)
