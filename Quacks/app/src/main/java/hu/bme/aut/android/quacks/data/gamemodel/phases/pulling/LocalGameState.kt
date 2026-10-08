package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient

data class LocalGameState(
    val remotePlayerData: PlayerData = PlayerData(),
    val currentBag: List<Ingredient> = emptyList(),
    val pendingChoices: List<DisplayChoice<LocalGameState>>? = null,
    val evalFunctions: List<Ingredient> = emptyList(),
    val cauldron: List<Field> = emptyList(),
    val startingPosition: Int =0,
    val ratBonus: Int = 1,
    val currentPosition: Int = startingPosition+ratBonus,
    val exploded: Boolean = false,
    val whitePoints: Int = 0,
    val whiteLimit: Int = 7,
    val additionalWhiteMove: Int = 0,
    val rubies: Int = 0,
    val victoryPoints: Int = 0,
    val selectedIngredient: Ingredient? = null,
    val nextIngredient: Ingredient? = null,
    val hasFlask: Boolean = true,
    val multiplier: Int = 1,
    val explosionProtection : Int = 0
)