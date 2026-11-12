package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ButterflyRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.GhostRuleSet2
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
class ButterflyRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: ButterflyRuleSet1
    private lateinit var testIngredient: Butterfly

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"




    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Butterfly(value = 1)
        testIngredientRule = ButterflyRuleSet1()


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun twoPlayerDrawTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            blackChips = 1
        )
        val fakePlayerDataSecond = PlayerData(
            name = "Teszt Játékos2",
            ready = false,
            masterBag = listOf(),
            blackChips = 1
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(
                testPlayerId to fakePlayerData,
                "test_player2" to fakePlayerDataSecond
            ),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)

        val firstViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val secondViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = "test_player2",
            gameState = updatedGameState,
            onScreenSwitch = {})
        val firstRewardState = firstViewModel.uiState.value
        val secondRewardState = secondViewModel.uiState.value

        assertEquals(1, firstRewardState.butterflyRewards.size)
        assertEquals(1, secondRewardState.butterflyRewards.size)

        verify(exactly = 1){
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
            mockRepository.addStartingPosition(testRoomId, "test_player2", 1)
        }

    }

    @Test
    fun twoPlayerFirstWinsTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            blackChips = 1
        )
        val fakePlayerDataSecond = PlayerData(
            name = "Teszt Játékos2",
            ready = false,
            masterBag = listOf(),
            blackChips = 0
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(
                testPlayerId to fakePlayerData,
                "test_player2" to fakePlayerDataSecond
            ),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)

        val firstViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val secondViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = "test_player2",
            gameState = updatedGameState,
            onScreenSwitch = {})
        val firstRewardState = firstViewModel.uiState.value
        val secondRewardState = secondViewModel.uiState.value

        assertEquals(2, firstRewardState.butterflyRewards.size)
        assertEquals(0, secondRewardState.butterflyRewards.size)

        verify(exactly = 1){
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
        }
        verify(exactly = 0){
            mockRepository.addStartingPosition(testRoomId, "test_player2", any())
            mockRepository.addRubies(testRoomId, "test_player2", any())
        }

    }

    @Test
    fun threePlayerTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            blackChips = 2
        )
        val fakePlayerDataSecond = PlayerData(
            name = "Teszt Játékos2",
            ready = false,
            masterBag = listOf(),
            blackChips = 0
        )
        val fakePlayerDataThird = PlayerData(
            name = "Teszt Játékos3",
            ready = false,
            masterBag = listOf(),
            blackChips = 1
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(
                testPlayerId to fakePlayerData,
                "test_player2" to fakePlayerDataSecond,
                "test_player3" to fakePlayerDataThird
            ),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)

        val firstViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            gameState = updatedGameState,
            onScreenSwitch = {})
        val secondViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = "test_player2",
            gameState = updatedGameState,
            onScreenSwitch = {})
        val thirdViewModel = RewardsScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = "test_player3",
            gameState = updatedGameState,
            onScreenSwitch = {})
        val firstRewardState = firstViewModel.uiState.value
        val secondRewardState = secondViewModel.uiState.value
        val thirdRewardState = thirdViewModel.uiState.value

        assertEquals(2, firstRewardState.butterflyRewards.size)
        assertEquals(0, secondRewardState.butterflyRewards.size)
        assertEquals(1, thirdRewardState.butterflyRewards.size)


        verify(exactly = 1){
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
            mockRepository.addStartingPosition(testRoomId, "test_player3", 1)
        }
        verify(exactly = 0){
            mockRepository.addStartingPosition(testRoomId, "test_player2", any())
            mockRepository.addRubies(testRoomId, "test_player2", any())
            mockRepository.addRubies(testRoomId, "test_player3", any())
        }

    }

}