package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R

@Composable
fun PriceTag(price: Int, modifier: Modifier= Modifier, fontSize: Int = 50) {
    Box(modifier = modifier,
        contentAlignment = Alignment.TopCenter)
    {
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.buborek_tabla_nagy), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
        Box(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight(),
            contentAlignment = Alignment.CenterStart)
        {
            MedievalText(inputString = "Price: $price", fontSize=fontSize)

        }
    }
}

@Preview
@Composable
fun PriceTagPreview(){
    PriceTag(price = 1, modifier = Modifier.width(100.dp).height(100.dp), fontSize = 25)
}