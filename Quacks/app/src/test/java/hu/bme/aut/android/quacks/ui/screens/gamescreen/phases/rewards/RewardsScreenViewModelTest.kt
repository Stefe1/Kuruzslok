package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.rewards

import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RewardsScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: RewardsScreenViewModel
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
    fun finalizeRoundTest() = runTest {

        val fakeFirebaseFlow = MutableSharedFlow<Room>(replay = 1)
        val testIngredient = IngredientEntity(type = "Mushroom", value = 4)
        val cauldron = listOf(FieldEntity(ingredient = testIngredient, fieldNumber = 4))
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient),
            cauldron = cauldron
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns fakeFirebaseFlow

        val localGameState = LocalGameState(cauldron= BoardFactory.generateBoardFromUsedCauldron(cauldron), currentPosition = 4)

        viewModel = RewardsScreenViewModel(repository = mockRepository, gameState = localGameState, roomId = testRoomId, playerId = testPlayerId, onScreenSwitch = {})
        advanceUntilIdle()

        viewModel.changePlayerToReady()

        verify(exactly = 1) {
            mockRepository.addRubies(testRoomId, testPlayerId, any())
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }

        val updatedPlayerData = fakePlayerData.copy(ready = true)
        val updatedRoom = fakeRoom.copy(players = mapOf(testPlayerId to updatedPlayerData))

        fakeFirebaseFlow.emit(updatedRoom)
        advanceUntilIdle()

        verify(exactly = 1) {
            mockRepository.updateRoomStatus(testRoomId, "DEATH")
        }
    }
}