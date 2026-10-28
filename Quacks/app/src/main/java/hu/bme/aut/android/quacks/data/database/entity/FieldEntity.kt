package hu.bme.aut.android.quacks.data.database.entity

data class FieldEntity(
    val fieldNumber: Int = 0,
    val ingredient: IngredientEntity = IngredientEntity(type = "", value = 0),
)