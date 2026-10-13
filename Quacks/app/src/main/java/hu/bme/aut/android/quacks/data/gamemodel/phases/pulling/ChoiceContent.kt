package hu.bme.aut.android.quacks.data.gamemodel.phases.pulling

sealed class ChoiceContent {
    data class Text(val text: String) : ChoiceContent()

    data class Icon(val iconId: Int, val value: Int) : ChoiceContent()

    data class Exchange(val iconId: Int, val fromValue: Int, val toValue: Int) : ChoiceContent()
}