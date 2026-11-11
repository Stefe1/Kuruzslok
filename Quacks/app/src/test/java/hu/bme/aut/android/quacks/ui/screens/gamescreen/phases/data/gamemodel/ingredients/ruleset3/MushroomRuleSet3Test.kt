package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MushroomRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test



@OptIn(ExperimentalCoroutinesApi::class)
class MushroomRuleSet3Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MushroomRuleSet3
    private lateinit var testIngredient: Mushroom

    @Before
    fun setup() {
        testIngredient = Mushroom(value = 1)
        testIngredientRule = MushroomRuleSet3()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeMushroomWithoutAWhiteTest() = runTest {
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
    fun placeMushroomWithAWhiteTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(
                listOf(
                    FieldEntity(
                        ingredient = IngredientEntity(
                            type = "White",
                            value = 1
                        ), fieldNumber = 1
                    )
                )
            ),
            currentPosition = 1,
            exploded = false,
            whitePoints = 0
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(3, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
    }
}