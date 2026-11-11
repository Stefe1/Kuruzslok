package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MushroomRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MushroomRuleSet4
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
class MushroomRuleSet4Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MushroomRuleSet4
    private lateinit var testIngredient: Mushroom

    @Before
    fun setup() {
        testIngredient = Mushroom(value = 1)
        testIngredientRule = MushroomRuleSet4()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeMushroomWithAWhiteTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            currentPosition = 0,
            exploded = false,
            whitePoints = 0
        )
        val whiteIngredient = White(value = 1)
        val whiteIngredientRule = WhiteSet1Rule()

        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        val finalGameState = whiteIngredientRule.execute(updatedGameState, whiteIngredient)
        assertEquals(3, finalGameState.currentPosition)
        val cauldron = finalGameState.cauldron
        assertNotNull( cauldron[finalGameState.currentPosition].ingredient)
    }
}