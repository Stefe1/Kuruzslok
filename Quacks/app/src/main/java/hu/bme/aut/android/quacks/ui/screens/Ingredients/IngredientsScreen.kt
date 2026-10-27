package hu.bme.aut.android.quacks.ui.screens.Ingredients

import android.R.attr.description
import android.annotation.SuppressLint
import android.content.res.Resources
import android.provider.Settings.Global.getString
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.common.internal.ResourceUtils
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.components.MedievalButton
import hu.bme.aut.android.quacks.ui.screens.Menu.MenuScreen

@SuppressLint("LocalContextResourcesRead")
@Composable
fun IngredientsScreen(back: ()-> Unit, continueButton: (GameConfig)-> Unit, viewModel: IngredientsScreenViewModel= viewModel()){

    val setValue by viewModel.uiSetValue.collectAsState()

    val ingredientList by viewModel.uiIngredientList.collectAsState()

    val choosenIngredient by viewModel.uiChoosenIngredient.collectAsState()

    val resourceName = "${ingredientList.get(choosenIngredient).name}_${ingredientList.get(choosenIngredient).set}"

    val context = LocalContext.current

    val resourceId = context.resources.getIdentifier(resourceName, "string", context.packageName)

    val descriptionText = if (resourceId != 0) {
        stringResource(id = resourceId)
    } else {
        "Description missing"
    }

    Box(){
        Image(painter = painterResource(id=R.drawable.tent), contentDescription = "a Button",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Board(namePlateText = if (setValue!=5) "Rule Set $setValue" else "Custom Rule Set"
                ,icon =painterResource(id=ingredientList.get(choosenIngredient).icon),
                width = 500, height = 250,
                namePlateLeft = {viewModel.decreaseSetValue()},
                namePlateRight = {viewModel.increaseSetValue()},
                description = descriptionText,
                topBoardLeft = {viewModel.decreaseChoosenIngredient()},
                topBoardRight = {viewModel.increaseChoosenIngredient()},
                boardButtonsAllowed = setValue==5 &&
                        (ingredientList.get(choosenIngredient).name!="pumpkin"
                                &&ingredientList.get(choosenIngredient).name!="white"
                                &&ingredientList.get(choosenIngredient).name!="butterfly"),
                boardLeft = {viewModel.decreaseIndividualSet()},
                boardRight = {viewModel.increaseIndividualSet()}
            )
        }
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Continue", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40, onClick = {continueButton(viewModel.createGameConfig())})
        }
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Bottom) {
            MedievalButton(inputString = "Back", modifier = Modifier.width(150.dp).height(80.dp), fontSize=40, onClick = back)
        }
    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape" // Itt kérjük a fekvő nézetet
)
@Composable
fun IngredientsScreenPreview(){
    IngredientsScreen(back = {}, continueButton = {})
}