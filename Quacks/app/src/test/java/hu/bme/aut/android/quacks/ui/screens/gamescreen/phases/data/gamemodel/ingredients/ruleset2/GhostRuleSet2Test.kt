package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset2

import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.GhostRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.GhostRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MushroomRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel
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
class GhostRuleSet2Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: GhostRuleSet2
    private lateinit var testIngredient: Ghost

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"
    private lateinit var viewModel: RewardsScreenViewModel




    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Ghost(value = 1)
        testIngredientRule = GhostRuleSet2()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig(ghostSet = "SET_2")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        var updatedGameState = gameState.copy()
        for (i in 1..3) {
            updatedGameState = testIngredientRule.execute(updatedGameState, testIngredient)
        }
        assertEquals(3, updatedGameState.currentPosition)

        viewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})

    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun exchangeOneGhostTest() = runTest {
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(4, choices.size)
        val choice = choices[0]
        viewModel.applyPopUpChoice(choice.onClick)
        val ghostRewards = viewModel.uiState.value.ghostRewards
        assertEquals(3, ghostRewards.size)
        verify(exactly = 1){
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Butterfly", value = 1))
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Ghost", value = 1))
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 1)
        }

    }

    @Test
    fun exchangeTwoGhostTest() = runTest {
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(4, choices.size)
        val choice = choices[1]
        viewModel.applyPopUpChoice(choice.onClick)
        val ghostRewards = viewModel.uiState.value.ghostRewards
        assertEquals(4, ghostRewards.size)
        verify(exactly = 1){
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Spider", value = 1))
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Skull", value = 2))
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 3)
        }
        verify(exactly = 2){
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Ghost", value = 1))
        }

    }

    @Test
    fun exchangeThreeGhostTest() = runTest {
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(4, choices.size)
        val choice = choices[2]
        viewModel.applyPopUpChoice(choice.onClick)
        val ghostRewards = viewModel.uiState.value.ghostRewards
        assertEquals(4, ghostRewards.size)
        verify(exactly = 1){
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, IngredientEntity("Mandrake", value = 4))
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 2)
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 6)
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
        }
        verify(exactly = 3){
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Ghost", value = 1))
        }

    }

    @Test
    fun keepGhostsTest() = runTest {
        val rewardState= viewModel.uiState.value
        assertNotNull(rewardState.pendingChoices)
        assertEquals(1, rewardState.pendingChoices!!.size)
        val choices = rewardState.pendingChoices[0]
        assertEquals(4, choices.size)
        val choice = choices[3]
        viewModel.applyPopUpChoice(choice.onClick)
        val ghostRewards = viewModel.uiState.value.ghostRewards
        assertEquals(0, ghostRewards.size)
        verify(exactly = 0){
            mockRepository.addIngredientToMasterBag(testRoomId, testPlayerId, any())
            mockRepository.addStartingPosition(testRoomId, testPlayerId, any())
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, any())
            mockRepository.addRubies(testRoomId, testPlayerId, any())
            mockRepository.removeIngredientFromMasterBag(testRoomId, testPlayerId, IngredientEntity("Ghost", value = 1))
        }
    }

}