package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PumpkinRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: PumpkinSet1Rule
    private lateinit var testIngredient: Pumpkin

    @Before
    fun setup() {
        testIngredient = Pumpkin(value = 1)
        testIngredientRule = PumpkinSet1Rule()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placePumpkinTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            currentPosition = 0,
            exploded = false,
            whitePoints = 0
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertTrue( cauldron[updatedGameState.currentPosition].ingredient is Pumpkin)
    }



}