package hu.bme.aut.android.quacks.ui.components

import android.R.attr.onClick
import android.accessibilityservice.GestureDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R

@Composable
fun Board(width: Int = 1000, height: Int = 440,icon: Painter, description: String=""){
    Row(modifier = Modifier.width(width.dp).height(height.dp)) {
        Column(modifier = Modifier.width((width*0.125f).dp).fillMaxHeight(),verticalArrangement = Arrangement.Center) {
            ArrowButton(onClick={})
        }
        Box(modifier = Modifier.width((width*0.75f).dp).fillMaxHeight(),){
            Image(painter = painterResource(id=R.drawable.nevtablas_tabla), contentDescription = "a Button",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize())
            Column(modifier = Modifier.width((width*0.75).dp).fillMaxHeight()) {
                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.25f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center)
                {
                    Image(painter = icon, contentDescription = "a Button",
                        contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxHeight(0.7f).fillMaxWidth(0.2f))
                }
                Row(modifier = Modifier.fillMaxHeight(0.8f).padding(start = 20.dp, end = 20.dp,top = 20.dp),
                    horizontalArrangement = Arrangement.Start)
                {
                    MedievalText(inputString = description)
                }
            }

        }
        Column(modifier = Modifier.width((width*0.125f).dp).fillMaxHeight(),verticalArrangement = Arrangement.Center) {
            ArrowButton(onClick={})
        }
    }
}

@Preview
@Composable
fun BoardPreview(){
    Board(icon =painterResource(id=R.drawable.buborek_nagy))
}