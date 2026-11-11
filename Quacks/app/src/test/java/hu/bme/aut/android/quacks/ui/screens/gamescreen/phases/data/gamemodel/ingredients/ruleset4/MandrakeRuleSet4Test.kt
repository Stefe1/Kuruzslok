package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MandrakeRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MandrakeRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MandrakeRuleSet4Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MandrakeRuleSet4
    private lateinit var testIngredient: Mandrake


    @Before
    fun setup() {
        testIngredient = Mandrake(value = 1)
        testIngredientRule = MandrakeRuleSet4()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    @Test
    fun placeMushroomWithThreePumpkinTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            currentPosition = 0,
            exploded = false,
            whitePoints = 0
        )

        var updatedGameState= testIngredientRule.execute(gameState, testIngredient)
        assertEquals(2, updatedGameState.currentPosition)

        updatedGameState= testIngredientRule.execute(updatedGameState, testIngredient)
        assertEquals(5, updatedGameState.currentPosition)

        updatedGameState= testIngredientRule.execute(updatedGameState, testIngredient)
        assertEquals(9, updatedGameState.currentPosition)

        updatedGameState= testIngredientRule.execute(updatedGameState, testIngredient)
        assertEquals(10, updatedGameState.currentPosition)
    }



}