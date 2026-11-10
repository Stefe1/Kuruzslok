package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory.VictoryScreenViewModel
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MushroomRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MushroomRuleSet1
    private lateinit var testIngredient: Mushroom

    @Before
    fun setup() {
        testIngredient = Mushroom(value = 1)
        testIngredientRule = MushroomRuleSet1()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeMushroomWithoutPumpkinTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            currentPosition = 0,
            exploded = false,
            whitePoints = 0
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
    }

    @Test
    fun placeMushroomWithAPumpkinTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(listOf(FieldEntity(ingredient = IngredientEntity(type = "Pumpkin", value = 1), fieldNumber = 1))),
            currentPosition = 1,
            exploded = false,
            whitePoints = 0
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(3, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
    }


    @Test
    fun placeMushroomWithThreePumpkinTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(
                listOf(
                    FieldEntity(ingredient = IngredientEntity(type = "Pumpkin", value = 1), fieldNumber = 1),
                    FieldEntity(ingredient = IngredientEntity(type = "Pumpkin", value = 1), fieldNumber = 2),
                    FieldEntity(ingredient = IngredientEntity(type = "Pumpkin", value = 1), fieldNumber = 3)
                )
            ),
            currentPosition = 3,
            exploded = false,
            whitePoints = 0
        )

        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(6, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
    }



}