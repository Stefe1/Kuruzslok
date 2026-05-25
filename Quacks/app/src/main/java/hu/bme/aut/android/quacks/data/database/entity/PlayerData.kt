package hu.bme.aut.android.quacks.data.database.entity

data class PlayerData(
    val name: String = "",
    val score: Int = 0,
    val isReady: Boolean = false,

    val currentPosition: Int = 0,
    val masterBag: List<IngredientEntity> = emptyList(),
)
