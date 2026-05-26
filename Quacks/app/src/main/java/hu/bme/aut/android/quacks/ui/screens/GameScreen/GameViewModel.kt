package hu.bme.aut.android.quacks.ui.screens.GameScreen

import android.R.attr.type
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.Field
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.LocalGameState
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.IngredientRule
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.factory.BoardFactory.generateEmptyBoard
import hu.bme.aut.android.quacks.factory.RuleFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

class GameViewModel(
    private val repository: GameRepository= GameRepository(),
    private val roomId: String,
) : ViewModel() {

    private val roomState = MutableStateFlow(Room())
    val _uiRoomState = roomState.asStateFlow()



    init {

        viewModelScope.launch {

            repository.observeRoom(roomId).collect { room ->
                if (room != null) {
                    roomState.update { room }

                }
            }
        }
    }
}




