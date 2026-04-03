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

@Composable
fun SelectedIngredient(modifier: Modifier= Modifier,icon: Painter?= null){
    Box(modifier=modifier, contentAlignment = Alignment.Center){
        Image(painter = painterResource(id= R.drawable.selected), contentDescription = "a Button",modifier.fillMaxSize())
        if (icon != null) {
            Image(painter = icon, contentDescription = "a Button",modifier=Modifier.fillMaxSize(0.6f))
        }
    }
}

@Preview
@Composable
fun SelectedIngredientPreview() {
    SelectedIngredient(modifier = Modifier.width(100.dp).height(100.dp), icon = painterResource(id=R.drawable.buborek_nagy))
}