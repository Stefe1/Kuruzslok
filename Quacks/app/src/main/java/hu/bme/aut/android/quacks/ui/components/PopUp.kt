package hu.bme.aut.android.quacks.ui.components

import android.R.attr.description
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key.Companion.I
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import hu.bme.aut.android.quacks.data.ingredients.display.DisplayChoice
import hu.bme.aut.android.quacks.data.ingredients.display.Enum.ContentType
import hu.bme.aut.android.quacks.factory.IconFactory

@Composable
fun PopUp(modifier: Modifier = Modifier, choices: List<DisplayChoice>, onChoiceClicked: ((LocalGameState) -> LocalGameState) -> Unit
){

    Column(modifier = modifier) {

            Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(),){
                Image(painter = painterResource(id=R.drawable.tabla), contentDescription = "a Button",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize())
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.Center) {

                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f).padding(start = 60.dp, end = 60.dp,top = 20.dp, bottom = 20.dp),
                        horizontalArrangement = Arrangement.Start)
                    {
                        LazyColumn(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(start = 20.dp, end = 20.dp,top = 20.dp)){
                            items(choices){ choice ->
                                Row(modifier = Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.fillMaxWidth(0.4f).fillMaxHeight(), verticalArrangement = Arrangement.Center){
                                        if (choice.contentType== ContentType.String){
                                            MedievalText(inputString = choice.content, textAlign = TextAlign.Start, fontSize = 30)
                                        }
                                        else if (choice.contentType== ContentType.Icon){
                                            IngredientIcon(value = choice.value!!, iconId = choice.content.toInt(), modifier = Modifier.fillMaxSize(0.6f))
                                        }
                                    }

                                    Column(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                                        MedievalButton( onClick = {onChoiceClicked(choice.onClick)}, inputString = "Select")
                                    }

                                    }
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                        }
                    }
                }

            }

        }
}

@Preview
@Composable
fun PopUpPreview(){
    PopUp(
        choices= listOf(
            DisplayChoice(ContentType.String, "Teszt 1", { it }),
            DisplayChoice(ContentType.String, "Teszt 2", { it })
        ),
        onChoiceClicked = {} // Üres lambda a preview-hoz
    )
}

@Composable
fun WarningPopUp(modifier: Modifier = Modifier, warningContents: @Composable ()-> Unit
){

    Column(modifier = modifier) {

        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(),){
            Image(painter = painterResource(id=R.drawable.tabla), contentDescription = "a Button",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize())
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.Center) {

                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f).padding(start = 60.dp, end = 60.dp,top = 20.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.Start)
                {
                    warningContents()
                }
            }

        }

    }
}

@Preview
@Composable
fun WarningPopUpPreview(){
    WarningPopUp(){
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            MedievalText(inputString = "valami")
            Spacer(modifier = Modifier.height(20.dp))
            MedievalText(inputString = "valami")
        }
    }
}