package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R

@Composable
fun WarningPopUp(modifier: Modifier = Modifier,onClicked: (()-> Unit)? = null, warningContents: @Composable ()-> Unit
){

    Column(modifier = modifier) {

        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(),){
            Image(painter = painterResource(id= R.drawable.tabla), contentDescription = "a Button",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize())
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.Center) {

                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f).padding(start = 60.dp, end = 60.dp,top = 20.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.Start)
                {
                    warningContents()
                }
            }
            if (onClicked != null){
                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding( bottom = 20.dp),
                    horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.Bottom)
                {
                    MedievalButton(modifier = Modifier.fillMaxWidth(0.4f).fillMaxHeight(0.2f), onClick = onClicked, inputString = "OK")
                }
            }

        }

    }
}

@Preview
@Composable
fun WarningPopUpPreview(){
    WarningPopUp(onClicked = {}){
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(),  horizontalAlignment = Alignment.CenterHorizontally) {
            MedievalText(inputString = "valami")
            Spacer(modifier = Modifier.height(20.dp))
            MedievalText(inputString = "valami")
        }
    }
}