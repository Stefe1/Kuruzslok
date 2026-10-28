package hu.bme.aut.android.quacks.data.database.entity

data class PlayerData(
    val name: String = "",
    val victoryPointsThisRound: Int = 0,
    val victoryPointsTotal: Int = 1,
    val ready: Boolean = false,
    val evalRoute: String = "DEFAULT", //Meghatározza, hogy melyik kiértékelési utat használja a játékos értékei DEFAULT: vásárlás és győzelmi pont, SHOP: csak vásárlás, VICTORY: csak győzelmi pont
    val currentPosition: Int = 0,
    val masterBag: List<IngredientEntity> = emptyList(),
    val cauldron: List<FieldEntity> = emptyList(),
    val startingPosition: Int = 0,
    val ratBonus: Int = 0,
    val rubies: Int = 1,
    val blackChips: Int = 0,
    val colour: String = "",
    val hasFlask: Boolean = true,
)
