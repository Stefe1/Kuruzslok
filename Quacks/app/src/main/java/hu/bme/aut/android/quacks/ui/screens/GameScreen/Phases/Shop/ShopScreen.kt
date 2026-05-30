package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop

import android.R.attr.name
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.ShoppingBoard
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel

@Composable
fun ShopScreen(viewModel: ShopScreenViewModel){
    val ingredientList by viewModel.shopInventory.collectAsState()

    val ingredientIndex by viewModel.uiIndex.collectAsState()
    val ingredientVarietyIndex by viewModel.uiVarietyIndex.collectAsState()
    Box(){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(start =10.dp), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Purchase", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40) {  }
        }

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ShoppingBoard(ingredient = ingredientList[ingredientIndex].shoppingItems[ingredientVarietyIndex].ingredient,
                namePlateText = ingredientList[ingredientIndex].name,
                description = "${ingredientList.get(ingredientIndex).name}_${ingredientList.get(ingredientIndex).set}",
                namePlateLeft = {viewModel.decreaseListIndex()},
                namePlateRight = {viewModel.increaseListIndex()},
                boardLeft = {viewModel.decreaseVarietyIndex()},
                boardRight = {viewModel.increaseVarietyIndex()},
                width = 500, height = 250)
        }
        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Continue", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40) {  }
        }
    }
}

