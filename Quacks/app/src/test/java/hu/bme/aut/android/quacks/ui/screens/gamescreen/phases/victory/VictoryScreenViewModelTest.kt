package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.victory

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory.VictoryScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
class VictoryScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: VictoryScreenViewModel
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        val testIngredient = IngredientEntity(type = "Mushroom", value = 4)
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = true,
            masterBag = listOf(testIngredient),
            cauldron = listOf(),
            victoryPointsThisRound = 1
        )
        val fakePlayerDataTwo = PlayerData(
            name = "Teszt Játékos2",
            ready = true,
            masterBag = listOf(testIngredient),
            cauldron = listOf(),
            victoryPointsThisRound = 2,
            evalRoute = "SHOP"
        )

        val fakeRoom = Room(
            status = "VICTORY",
            players = mapOf(testPlayerId to fakePlayerData,
                "test_player2" to fakePlayerDataTwo),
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
    fun updateVictoryPointsTest() = runTest {
        viewModel = VictoryScreenViewModel(mockRepository, testRoomId, testPlayerId)

        verify(exactly = 1) {
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 1)
            mockRepository.updatePlayerRatBonuses(testRoomId, "test_player2", 1)

            mockRepository.addVictoryPoints(testRoomId, "test_player2", 0)

            mockRepository.updatePlayerRatBonuses(testRoomId, testPlayerId, 0)
        }


    }



}

