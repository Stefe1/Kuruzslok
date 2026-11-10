package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SpiderRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.components.Board
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop.ShopScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
class SpiderRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: SpiderRuleSet1
    private lateinit var testIngredient: Spider

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Spider(value = 1)
        testIngredientRule = SpiderRuleSet1()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeSpiderOnTheLastFieldTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val rewardState= testIngredientRule.evaluateAtEnd(updatedGameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState))
        assertEquals(1, rewardState.spiderRewards.size)
        assertEquals(1, rewardState.spiderRewards[0].count)
        assertEquals(R.drawable.rubint_nagy, rewardState.spiderRewards[0].iconId)

        verify(exactly = 1) {
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
        }
    }

    @Test
    fun placeSpiderNotOnTheLastFieldTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )


        val pumpkinIngredientRule = PumpkinSet1Rule()
        val pumpkinIngredient = Pumpkin(value = 1)
        val pumpkinGameState = pumpkinIngredientRule.execute(testIngredientRule.execute(gameState, testIngredient), pumpkinIngredient)

        val updatedGameState = pumpkinIngredientRule.execute(pumpkinGameState, pumpkinIngredient)
        assertEquals(3, updatedGameState.currentPosition)
        assertNotNull(updatedGameState.evalFunctions)

        val rewardState= testIngredientRule.evaluateAtEnd(updatedGameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState))
        assert(rewardState.spiderRewards.isEmpty())



    }



}