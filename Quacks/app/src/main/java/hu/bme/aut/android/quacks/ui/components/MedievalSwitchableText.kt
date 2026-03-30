package hu.bme.aut.android.quacks.ui.components

import android.R.attr.onClick
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R

@Composable
fun MedievalSwitchableText(modifier: Modifier=Modifier, fontSize: Int = 50, inputString: String = "",
                           leftArrow: () -> Unit = {},
                           rightArrow: () -> Unit = {}
                           ) {

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        ArrowButton(modifier = Modifier.fillMaxWidth(0.125f).fillMaxHeight(0.4f), onClick= leftArrow)
        Box(modifier = Modifier.fillMaxWidth((6f/7f)).fillMaxHeight(),
            contentAlignment = Alignment.Center)
        {
            Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.tabla), contentDescription = "Medieval Button", contentScale = ContentScale.FillBounds,)
            MedievalText(inputString = inputString,
                color = Color.White,
                fontSize = fontSize,
                textAlign = TextAlign.Center,
            )
        }
        ArrowButton(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.4f), left = false, onClick= rightArrow)
    }

}

@Preview
@Composable
fun MedievalSwitchableTextPreview(){
    MedievalSwitchableText(inputString = "E")
}