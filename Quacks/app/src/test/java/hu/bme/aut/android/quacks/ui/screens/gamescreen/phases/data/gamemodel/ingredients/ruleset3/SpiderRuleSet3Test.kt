package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SpiderRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.SpiderRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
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
class SpiderRuleSet3Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: SpiderRuleSet3
    private lateinit var testIngredient: Spider

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"




    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Spider(value = 1)
        testIngredientRule = SpiderRuleSet3()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig(spiderSet = "SET_3")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeSpiderWithSevenWhitePointsTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            whitePoints = 7
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull(updatedGameState.evalFunctions)
        val viewModel = RewardsScreenViewModel(repository = mockRepository, roomId = testRoomId, playerId = testPlayerId, gameState = updatedGameState, onScreenSwitch = {})
        val rewardState= viewModel.uiState.value
        assertEquals(0, rewardState.spiderRewards.size)
        val newGameState = rewardState.localGameState
        assertTrue(cauldron!=newGameState.cauldron)
        assertEquals(2, newGameState.currentPosition)
        assertTrue(newGameState.cauldron[2].ingredient is Spider)


        verify(exactly = 1) {
            mockRepository.updatePlayerCauldron(testRoomId, testPlayerId, any())
        }
    }

    @Test
    fun placeSpiderWithoutSevenWhitePointsTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
            whitePoints = 6
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull(updatedGameState.evalFunctions)
        val viewModel = RewardsScreenViewModel(repository = mockRepository, roomId = testRoomId, playerId = testPlayerId, gameState = updatedGameState, onScreenSwitch = {})
        val rewardState= viewModel.uiState.value
        assertEquals(0, rewardState.spiderRewards.size)
        val newGameState = rewardState.localGameState
        assertTrue(cauldron==newGameState.cauldron)
        assertEquals(1, newGameState.currentPosition)
        assertTrue(newGameState.cauldron[2].ingredient==null)


        verify(exactly = 0) {
            mockRepository.updatePlayerCauldron(testRoomId, testPlayerId, any())
        }
    }



}