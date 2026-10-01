package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient

data class LocalGameState(
    val remotePlayerData: PlayerData = PlayerData(), // A netes adat
    val currentBag: List<Ingredient> = emptyList(),  // A jelenlegi (kevert) zsák
    val pendingChoices: List<DisplayChoice<LocalGameState>>? = null,// A felugró ablakhozÍ
    val evalFunctions: List<Ingredient> = emptyList(),
    val cauldron: List<Field> = emptyList(), // A letett zsetonok listája
    val startingPosition: Int =0,
    val ratBonus: Int = 1,
    val currentPosition: Int = startingPosition+ratBonus,
    val exploded: Boolean = false,
    val whitePoints: Int = 0,
    val selectedIngredient: Ingredient? = null,
    val nextIngredient: Ingredient? = null,
    val hasFlask: Boolean = true,
    val multiplier: Int = 1,
    val explosionProtection : Int = 0
)