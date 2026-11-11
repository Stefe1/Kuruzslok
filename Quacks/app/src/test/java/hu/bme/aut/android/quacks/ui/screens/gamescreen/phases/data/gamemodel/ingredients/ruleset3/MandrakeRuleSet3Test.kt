package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MandrakeRuleSet3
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
class MandrakeRuleSet3Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MandrakeRuleSet3
    private lateinit var testIngredient: Mandrake
    private lateinit var whiteIngredient: White
    private lateinit var whiteIngredientRule: WhiteSet1Rule


    @Before
    fun setup() {
        testIngredient = Mandrake(value = 1)
        testIngredientRule = MandrakeRuleSet3()
        whiteIngredient = White(value = 1)
        whiteIngredientRule = WhiteSet1Rule()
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
            whitePoints = 7
        )

        var updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(8, updatedGameState.whiteLimit)
        updatedGameState = whiteIngredientRule.execute(updatedGameState, whiteIngredient)
        assertEquals(8, updatedGameState.whitePoints)
        assertEquals(false, updatedGameState.exploded)

        for (i in 1..2){
            updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
        }

        assertEquals(9, updatedGameState.whiteLimit)
        updatedGameState = whiteIngredientRule.execute(updatedGameState, whiteIngredient)
        assertEquals(9, updatedGameState.whitePoints)
        assertEquals(false, updatedGameState.exploded)

        updatedGameState = whiteIngredientRule.execute(updatedGameState, whiteIngredient)
        assertEquals(10, updatedGameState.whitePoints)
        assertEquals(true, updatedGameState.exploded)

    }



}