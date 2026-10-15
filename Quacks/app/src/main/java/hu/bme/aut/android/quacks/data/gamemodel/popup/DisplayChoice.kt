package hu.bme.aut.android.quacks.data.gamemodel.popup

data class DisplayChoice<T>(
    val content: ChoiceContent,
    val onClick: (T)-> T,
)