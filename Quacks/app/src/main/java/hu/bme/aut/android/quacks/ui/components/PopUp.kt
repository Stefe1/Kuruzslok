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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.ChoiceContent
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Enum.ContentType

@Composable
fun<T> PopUp(modifier: Modifier = Modifier, choices: List<DisplayChoice<T>>, onChoiceClicked: ((T) -> T) -> Unit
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

                                        when(choice.content){
                                            is ChoiceContent.Text -> {
                                                MedievalText(inputString = choice.content.text, textAlign = TextAlign.Start, fontSize = 30)
                                            }
                                            is ChoiceContent.Icon ->{
                                                IngredientIcon(value = choice.content.value, iconId = choice.content.iconId, modifier = Modifier.fillMaxSize(0.6f))
                                            }

                                            else -> {}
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
    PopUp<LocalGameState>(
        choices= listOf(
            DisplayChoice(content = ChoiceContent.Text("Teszt1"), onClick = {it}),
            DisplayChoice(content = ChoiceContent.Text("Teszt2"), { it })
        ),
        onChoiceClicked = {}
    )
}

