package hu.bme.aut.android.quacks.data.ingredients.display

import androidx.compose.ui.graphics.painter.Painter
import hu.bme.aut.android.quacks.data.ingredients.display.Enum.ContentType

data class DisplayIngredient(
    val set: Int,
    val name: String,
    val icon: Int
)

