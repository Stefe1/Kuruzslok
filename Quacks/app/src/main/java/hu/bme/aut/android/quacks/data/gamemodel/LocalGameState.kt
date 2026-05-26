package hu.bme.aut.android.quacks.data.gamemodel

import hu.bme.aut.android.quacks.data.Field
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.display.DisplayChoice

data class LocalGameState(
    val remotePlayerData: PlayerData = PlayerData(), // A netes adat
    val currentBag: List<Ingredient> = emptyList(),  // A jelenlegi (kevert) zsák
    val pendingChoices: List<DisplayChoice>? = null,// A felugró ablakhozÍ
    val evalFunctions: List<Ingredient>? = null,
    val cauldron: List<Field> = emptyList(), // A letett zsetonok listája
    val startingPosition: Int =0,
    val ratBonus: Int = 1,
    val currentPosition: Int = startingPosition+ratBonus,
    val exploded: Boolean = false,
    val whitePoints: Int = 0,
    val selectedIngredient: Ingredient? = null,
    val nextIngredient: Ingredient? = null,
    val hasFlask: Boolean = true,
)