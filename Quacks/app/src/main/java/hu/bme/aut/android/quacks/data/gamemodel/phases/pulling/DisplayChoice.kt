package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType

data class DisplayChoice<T>(
    val contentType: ContentType,
    val content: String,
    val onClick: (T)-> T,
    val value: Int? = null
)