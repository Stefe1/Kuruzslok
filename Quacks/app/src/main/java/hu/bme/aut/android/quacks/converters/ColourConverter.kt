package hu.bme.aut.android.quacks.converters

import androidx.compose.ui.graphics.Color

object ColourConverter {
    fun convertStringToColour(colour: String): Color {
        return when (colour) {
            "Blue" -> Color.Blue
            "Red" -> Color.Red
            "Yellow" -> Color.Yellow
            "Green" -> Color.Green
            else -> Color.Black
        }
    }
}