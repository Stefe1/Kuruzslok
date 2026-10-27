package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop

import android.R.attr.name
import android.annotation.SuppressLint
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.Flask
import hu.bme.aut.android.quacks.ui.components.MedievalBoard
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.components.MedievalText
import hu.bme.aut.android.quacks.ui.components.ShoppingBoard
import hu.bme.aut.android.quacks.ui.components.WarningPopUp
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel

@SuppressLint("LocalContextResourcesRead")
@Composable
fun ShopScreen(viewModel: ShopScreenViewModel){
    val state by viewModel.uiState.collectAsState()

    val currentShopList = state.shopInventory[state.uiIndex]
    val currentShopItem = currentShopList.shoppingItems[state.uiVarietyIndex]

    val resourceName = "${currentShopList.name}_${currentShopList.set}"

    val context = LocalContext.current

    val resourceId = context.resources.getIdentifier(resourceName, "string", context.packageName)

    val descriptionText = if (resourceId != 0) {
        stringResource(id = resourceId)
    } else {
        "Description missing"
    }

    Box(){
        Image(
            painter = painterResource(id=R.drawable.tent),
            contentDescription = "Tent Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize().padding(start =10.dp), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(
                inputString = "Purchase",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=40,
                isEnabled = currentShopItem.cost <= state.budget&& !state.isReady
            ) {
                viewModel.purchaseIngredient()
            }
        }

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ShoppingBoard(
                ingredient = currentShopItem.ingredient,
                namePlateText = currentShopList.name,
                description = descriptionText,
                namePlateLeft = { viewModel.decreaseListIndex() },
                namePlateRight = { viewModel.increaseListIndex() },
                boardLeft = { viewModel.decreaseVarietyIndex() },
                boardRight = { viewModel.increaseVarietyIndex() },
                width = 500,
                height = 250,
                cost = currentShopItem.cost,
                onlyVariety = currentShopList.shoppingItems.size==1
            )
        }

        Column(modifier = Modifier.fillMaxSize().padding(end =10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(
                inputString = "Continue",
                modifier = Modifier.width(150.dp).height(80.dp),
                fontSize=40,
                isEnabled = !state.isReady
            ) {
                viewModel.changePlayerToReady()
            }
        }
        Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.End) {
            MedievalBoard(modifier = Modifier.width(100.dp).height(100.dp), fontSize=20, inputString = "Budget: ${state.budget}")
        }
        Row(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (state.isReady){
                WarningPopUp ( modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight(0.7f)){
                    MedievalText("You have to wait until the others finish their round")
                }
            }

        }
    }
}

