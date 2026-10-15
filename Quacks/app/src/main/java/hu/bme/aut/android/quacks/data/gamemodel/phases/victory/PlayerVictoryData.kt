package hu.bme.aut.android.quacks.data.gamemodel.phases.victory

import androidx.compose.ui.graphics.Color

data class PlayerVictoryData(
    val playerColour: Color = Color.Black,
    val totalVictoryPoint: Int = 0,
    val thisRoundVictoryPoint: Int = 0,
)