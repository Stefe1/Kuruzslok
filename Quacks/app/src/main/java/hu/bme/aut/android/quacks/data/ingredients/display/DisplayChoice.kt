package hu.bme.aut.android.quacks.data.ingredients.display

import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import hu.bme.aut.android.quacks.data.ingredients.display.Enum.ContentType

data class DisplayChoice(
    val contentType: ContentType,
    val content: String,
    val onClick: (LocalGameState)-> LocalGameState,
    val value: Int? = null
)