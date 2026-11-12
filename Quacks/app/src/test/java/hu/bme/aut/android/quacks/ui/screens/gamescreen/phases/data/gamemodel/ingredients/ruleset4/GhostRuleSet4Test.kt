package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset4

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.GhostRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MushroomRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.SpiderRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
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
class GhostRuleSet4Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: GhostRuleSet4
    private lateinit var testIngredient: Ghost

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"




    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Ghost(value = 1)
        testIngredientRule = GhostRuleSet4()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig(ghostSet = "SET_4")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun exchangeMushroomWithValueOneTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val otherTestIngredient = Mushroom(value = 1)
        val otherTestIngredientRule = MushroomRuleSet4()
        var updatedGameState = otherTestIngredientRule.execute(gameState, otherTestIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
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
        assertEquals(1, choices.size)
        val choice = choices[0]
        viewModel.applyPopUpChoice(choice.onClick)

        val finalRewardState = viewModel.uiState.value
        assertEquals(1, finalRewardState.ghostRewards.size)
        assertEquals(2, finalRewardState.ghostRewards[0].ingredientValue)
        verify(exactly = 1) {
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 2))
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 1))
        }
    }

    @Test
    fun exchangeMushroomWithValueTwoTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val otherTestIngredient = Mushroom(value = 2)
        val otherTestIngredientRule = MushroomRuleSet4()
        var updatedGameState = otherTestIngredientRule.execute(gameState, otherTestIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)

        assertEquals(4, updatedGameState.currentPosition)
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
        assertEquals(1, choices.size)
        val choice = choices[0]
        viewModel.applyPopUpChoice(choice.onClick)

        val finalRewardState = viewModel.uiState.value
        assertEquals(1, finalRewardState.ghostRewards.size)
        assertEquals(4, finalRewardState.ghostRewards[0].ingredientValue)
        verify(exactly = 1) {
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 4))
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 2))
        }
    }

    @Test
    fun exchangeMushroomWithValueThreeTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val otherTestIngredient = Mushroom(value = 1)
        val otherTestIngredientRule = MushroomRuleSet4()
        var updatedGameState = otherTestIngredientRule.execute(gameState, otherTestIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
        updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)

        assertEquals(4, updatedGameState.currentPosition)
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
        assertEquals(1, finalRewardState.ghostRewards.size)
        assertEquals(4, finalRewardState.ghostRewards[0].ingredientValue)
        verify(exactly = 1) {
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 4))
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Mushroom", value = 1))
        }
    }

}