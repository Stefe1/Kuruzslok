package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.Mushroom
import hu.bme.aut.android.quacks.factory.IconFactory

@Composable
fun SelectedIngredient(modifier: Modifier= Modifier,ingredient: Ingredient){
    Box(modifier=modifier, contentAlignment = Alignment.Center){
        Image(painter = painterResource(id= R.drawable.selected), contentDescription = "a Button",modifier.fillMaxSize())
        IngredientIcon(iconId = IconFactory.buildIconId(ingredient), value = ingredient.value, modifier = Modifier.fillMaxSize(0.65f))
    }
}

@Preview
@Composable
fun SelectedIngredientPreview() {
    SelectedIngredient(modifier = Modifier.width(100.dp).height(100.dp), ingredient = Mushroom(1))
}