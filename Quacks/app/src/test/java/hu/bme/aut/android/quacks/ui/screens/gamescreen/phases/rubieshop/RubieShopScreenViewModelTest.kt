package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.rubieshop

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop.RubieShopScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop.VictoryShopScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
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
class RubieShopScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: RubieShopScreenViewModel
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    @Test
    fun buyWithSufficientFundsTest() = runTest {
        val testIngredient = IngredientEntity(type = "Mushroom", value = 4)
        val cauldron = listOf(FieldEntity(ingredient = testIngredient, fieldNumber = 4))
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient),
            cauldron = cauldron,
            rubies = 4,
            hasFlask = false
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = RubieShopScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId
        )
        viewModel.fillFlask()
        viewModel.buyStartingPosition()

        viewModel.changePlayerToReady()
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
            mockRepository.updatePlayerFlask(testRoomId, testPlayerId, true)
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
        }
        verify(exactly = 2) {
            mockRepository.addRubies(testRoomId, testPlayerId, -2)
        }
    }

    @Test
    fun buyWithInSufficientFundsTest() = runTest {
        val testIngredient = IngredientEntity(type = "Mushroom", value = 2)
        val cauldron = listOf(FieldEntity(ingredient = testIngredient, fieldNumber = 2))
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient),
            cauldron = cauldron,
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig()

        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        val localGameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(cauldron),
            currentPosition = 2
        )

        viewModel = RubieShopScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId
        )
        viewModel.fillFlask()
        viewModel.buyStartingPosition()
        viewModel.changePlayerToReady()

        verify(exactly = 0) {
            mockRepository.addRubies(testRoomId, testPlayerId, -2)
            mockRepository.updatePlayerFlask(testRoomId, testPlayerId, true)
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
        }
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }
    }
}