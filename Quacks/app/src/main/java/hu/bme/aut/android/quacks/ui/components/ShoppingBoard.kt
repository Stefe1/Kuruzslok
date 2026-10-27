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
import androidx.compose.foundation.layout.width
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
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.factory.IconFactory

@Composable
fun ShoppingBoard(width: Int = 700, height: Int = 440, namePlateText: String="", description: String="",
                  namePlateLeft: () -> Unit = {},
                  namePlateRight: () -> Unit = {},
                  boardLeft: () -> Unit = {},
                  boardRight: () -> Unit = {},
                  ingredient: Ingredient,
                  onlyVariety: Boolean = false,
                  cost: Int
){
    val descriptionFontSize = 15 - description.count() / 100

    Box(modifier = Modifier.width(width.dp).height(height.dp)){
        Column(modifier = Modifier.width(width.dp).height(height.dp)) {
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.15f),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center)
            {
                MedievalSwitchableText(inputString = namePlateText,modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(), leftArrow = namePlateLeft, rightArrow = namePlateRight)

            }
            Spacer(modifier = Modifier.fillMaxHeight(0.05f))
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {

                Column(modifier = Modifier.fillMaxWidth(0.125f).fillMaxHeight(),verticalArrangement = Arrangement.Center){
                    if (!onlyVariety){
                        ArrowButton(onClick=boardLeft, height = 80, width = 60)
                    }
                }
                Box(modifier = Modifier.fillMaxWidth((6f/7f)).fillMaxHeight(),){
                    Image(painter = painterResource(id= R.drawable.nevtablas_tabla), contentDescription = "a Button",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize())
                    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.25f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center)
                        {
                            IngredientIcon(value = ingredient.value,
                                iconId = IconFactory.buildIconId(ingredient),
                                modifier = Modifier.fillMaxHeight(0.7f).fillMaxWidth(0.2f),
                                fontSize = 25
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f).padding(start = 20.dp, end = 20.dp,top = 20.dp),
                            horizontalArrangement = Arrangement.Start)
                        {
                            MedievalText(inputString = description, fontSize = descriptionFontSize, color = Color.White, )
                        }
                    }

                }
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(),verticalArrangement = Arrangement.Center){
                    if (!onlyVariety){
                        ArrowButton(onClick=boardRight, height = 80, width = 60, left = false)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Bottom) {
            PriceTag(price = cost, modifier = Modifier.fillMaxWidth(0.20f).fillMaxHeight(0.15f), fontSize = 20)
        }
    }
}

@Preview
@Composable
fun ShoppingBoardPreview(){
    ShoppingBoard(namePlateText = "Name", description = "Description", ingredient = Mushroom(value = 1), cost = 1, onlyVariety = false)
}