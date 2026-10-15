package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.popup.DisplayChoice

data class LocalGameState(
    val remotePlayerData: PlayerData = PlayerData(),
    val currentBag: List<Ingredient> = emptyList(),
    val evalFunctions: List<Ingredient> = emptyList(),
    val cauldron: List<Field> = emptyList(),
    val startingPosition: Int =0,
    val ratBonus: Int = 1,
    val currentPosition: Int = startingPosition+ratBonus,
    val exploded: Boolean = false,
    val whitePoints: Int = 0,
    val whiteLimit: Int = 7,
    val selectedIngredient: Ingredient? = null,
    val pendingChoices: List<DisplayChoice<LocalGameState>>? = null,
    val nextIngredient: Ingredient? = null,
    val hasFlask: Boolean = true,
    val multiplier: Int = 1,
    val optionalVariables: Map<String, Int> = emptyMap(),
    val mushroomBank: MushroomBank = MushroomBank(),
    val finishedPulling: Boolean = false
)