package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SpiderRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.SpiderRuleSet4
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
class SpiderRuleSet4Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: SpiderRuleSet4
    private lateinit var testIngredient: Spider

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"




    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Spider(value = 1)
        testIngredientRule = SpiderRuleSet4()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig(spiderSet = "SET_4")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun buyRubyTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val oneTestIngredient = Spider(value = 2)
        val updatedGameState = testIngredientRule.execute(gameState, oneTestIngredient)
        assertEquals(2, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val viewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(2, choices.size)
        val choice = choices[0]
        viewModel.applyPopUpChoice(choice.onClick)

        val finalRewardState = viewModel.uiState.value
        assertEquals(1, finalRewardState.spiderRewards.size)
        assertEquals(1, finalRewardState.spiderRewards[0].count)
        verify(exactly = 1) {
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
            mockRepository.addRubies(testRoomId, testPlayerId, -1)
        }
    }

    @Test
    fun dontBuyRubyTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val oneTestIngredient = Spider(value = 2)
        val updatedGameState = testIngredientRule.execute(gameState, oneTestIngredient)
        assertEquals(2, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val viewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(2, choices.size)
        val choice = choices[1]
        viewModel.applyPopUpChoice(choice.onClick)

        val finalRewardState = viewModel.uiState.value
        assertEquals(0, finalRewardState.spiderRewards.size)
        verify(exactly = 0) {
            mockRepository.addStartingPosition(testRoomId, testPlayerId, any())
            mockRepository.addRubies(testRoomId, testPlayerId, any())
        }
    }

    @Test
    fun notEnoughRubiesTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            rubies = 0
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig(spiderSet = "SET_4")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val oneTestIngredient = Spider(value = 2)
        val updatedGameState = testIngredientRule.execute(gameState, oneTestIngredient)
        assertEquals(2, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val viewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertTrue(rewardState.pendingChoices.isNullOrEmpty() )



    }



}