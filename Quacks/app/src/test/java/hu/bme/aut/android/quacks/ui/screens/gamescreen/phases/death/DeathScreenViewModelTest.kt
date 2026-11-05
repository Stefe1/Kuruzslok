package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.death

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop.ShopScreenViewModel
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
class DeathScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: DeathScreenViewModel
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        val testIngredient = IngredientEntity(type = "Mushroom", value = 4)
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient),
            cauldron = listOf()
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
    fun notExplodedTest() = runTest {
        val localGameState = LocalGameState(
            cauldron = listOf(),
            currentPosition = 0,
            exploded = false,
            whitePoints = 0
        )
        viewModel= DeathScreenViewModel(
            repository = mockRepository,
            localGameState = localGameState,
            roomId = testRoomId,
            playerId = testPlayerId
        )
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }

    }

    @Test
    fun explodedTest() = runTest {
        val localGameState = LocalGameState(
            cauldron = listOf(),
            currentPosition = 0,
            exploded = true,
            whitePoints = 8,
            whiteLimit = 7
        )
        viewModel= DeathScreenViewModel(
            repository = mockRepository,
            localGameState = localGameState,
            roomId = testRoomId,
            playerId = testPlayerId
        )

        viewModel.changePlayerEvalRoute("SHOP")
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
            mockRepository.updatePlayerEvalRoute(testRoomId, testPlayerId, "SHOP")
        }

    }

}