package hu.bme.aut.android.quacks.ui.screens.Ingredients

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.ingredients.display.DisplayIngredient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class IngredientsScreenViewModel(
) : ViewModel(){

    private val _setValue= MutableStateFlow(1)
    val uiSetValue = _setValue.asStateFlow()

    private val _ingredientList= MutableStateFlow(listOf<DisplayIngredient>(
        DisplayIngredient(1,"mushroom", icon = R.drawable.ingredient_mushroom),
        DisplayIngredient(1,"pumpkin", icon = R.drawable.ingredient_pumpkin),
        DisplayIngredient(1,"skull", icon = R.drawable.ingredient_skull),
        DisplayIngredient(1,"white", icon = R.drawable.ingredient_white),
        DisplayIngredient(1,"spider", icon = R.drawable.ingredient_spider),
        DisplayIngredient(1,"butterfly", icon = R.drawable.ingredient_butterfly),
        DisplayIngredient(1,"ghost", icon = R.drawable.ingredient_ghost),
        DisplayIngredient(1,"mandrake", icon = R.drawable.ingredient_mandrake)
    ))

    val uiIngredientList = _ingredientList.asStateFlow()

    private val _choosenIngredient = MutableStateFlow(0)

    val uiChoosenIngredient = _choosenIngredient.asStateFlow()

    private val _individualSet = MutableStateFlow(1)

    fun increaseSetValue(){
        _setValue.update { if (it < 5) it + 1 else 1 }
        updateIngredients()
    }
    fun decreaseSetValue(){
        _setValue.update { if (it > 1) it - 1 else 5 }
        updateIngredients()
    }

    fun increaseChoosenIngredient(){
        _choosenIngredient.update { (it + 1)%8 }
        _individualSet.update { _ingredientList.value.get(_choosenIngredient.value).set }
    }
    fun decreaseChoosenIngredient(){
        _choosenIngredient.update { if (it > 0) it - 1 else 7 }
        _individualSet.update { _ingredientList.value.get(_choosenIngredient.value).set }
    }

    fun increaseIndividualSet(){
        _individualSet.update { if (it < 4) it + 1 else 1 }
        _ingredientList.update { it.mapIndexed { index, ingredient -> if (index==_choosenIngredient.value) ingredient.copy(set = _individualSet.value) else ingredient.copy() } }
    }

    fun decreaseIndividualSet(){
        _individualSet.update { if (it > 1) it - 1 else 4 }
        _ingredientList.update { it.mapIndexed { index, ingredient -> if (index==_choosenIngredient.value) ingredient.copy(set = _individualSet.value) else ingredient.copy() } }
    }


    private fun updateIngredients(){
        if (_setValue.value != 5){_ingredientList.update { it.map { ingredient -> ingredient.copy(set = _setValue.value) } }}
        else{_ingredientList.update { it.map { ingredient -> ingredient.copy(set = 1) } }}
    }

    fun createGameConfig(): GameConfig{
        val ingredientMap = _ingredientList.value.associate {
            it.name to "SET_${it.set}"
        }

        return GameConfig(
            whiteSet = ingredientMap["white"] ?: "SET_1",
            pumpkinSet = ingredientMap["pumpkin"] ?: "SET_1",
            mushroomSet = ingredientMap["mushroom"] ?: "SET_1",
            skullSet = ingredientMap["skull"] ?: "SET_1",
            spiderSet = ingredientMap["spider"] ?: "SET_1",
            butterflySet = ingredientMap["butterfly"] ?: "SET_1",
            ghostSet = ingredientMap["ghost"] ?: "SET_1",
            mandrakeSet = ingredientMap["mandrake"] ?: "SET_1"
        )
    }


}