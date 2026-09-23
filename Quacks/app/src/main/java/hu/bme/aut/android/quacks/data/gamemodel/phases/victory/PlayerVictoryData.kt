package hu.bme.aut.android.quacks.data.gamemodel.phases.victory

import androidx.compose.ui.graphics.Color
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice

data class PlayerVictoryData(
    val playerColour: Color = Color.Black,
    val totalVictoryPoint: Int = 0,
    val thisRoundVictoryPoint: Int = 0,
)