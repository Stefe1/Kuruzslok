package hu.bme.aut.android.quacks.data.database.entity

import kotlinx.serialization.Serializable

@Serializable
data class GameConfig(
    val whiteSet: String = "SET_1",
    val pumpkinSet: String = "SET_1",
    val mushroomSet: String = "SET_1",
    val skullSet: String = "SET_1",
    val spiderSet: String = "SET_1",
    val butterflySet: String = "SET_1",
    val ghostSet: String = "SET_1",
    val mandrakeSet: String = "SET_1"
)
