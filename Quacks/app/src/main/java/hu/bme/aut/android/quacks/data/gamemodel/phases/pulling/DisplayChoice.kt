package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType

data class DisplayChoice<T>(
    val content: ChoiceContent,
    val onClick: (T)-> T,
)