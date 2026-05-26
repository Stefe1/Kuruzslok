package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType

data class DisplayChoice(
    val contentType: ContentType,
    val content: String,
    val onClick: (LocalGameState)-> LocalGameState,
    val value: Int? = null
)