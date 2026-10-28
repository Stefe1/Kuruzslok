package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity

data class PlayerBoardState(
    val playerIdentifier: PlayerIdentifier = PlayerIdentifier(),
    val cauldron: List<Field> = emptyList(),
    val startingPosition: Int = 0,
    val ratBonus: Int = 0,
)