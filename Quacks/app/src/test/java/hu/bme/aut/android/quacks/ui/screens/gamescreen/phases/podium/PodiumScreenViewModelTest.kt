package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.podium

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Podium.PodiumScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop.RubieShopScreenViewModel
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
class PodiumScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: PodiumScreenViewModel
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
    fun podiumWithoutTiesTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            cauldron = listOf(),
            rubies = 4,
            hasFlask = false,
            colour = "RED",
            victoryPointsTotal = 10,
        )
        val fakeplayerTwo = fakePlayerData.copy(name = "Teszt Játékos2", colour = "BLUE", victoryPointsTotal = 1)

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData,
                "test_player2" to fakeplayerTwo),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = PodiumScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId
        )
        val firstPlace = viewModel._uiPlayers.value.filter { it.placement == 1 }
        assertEquals(1,firstPlace.size)
        assertEquals("Teszt Játékos", firstPlace[0].playerName)
        val secondPlace = viewModel._uiPlayers.value.filter { it.placement == 2 }
        assertEquals(1,secondPlace.size)
        assertEquals("Teszt Játékos2", secondPlace[0].playerName)

    }

    @Test
    fun podiumWithTiesTest() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            cauldron = listOf(),
            rubies = 4,
            hasFlask = false,
            colour = "RED",
            victoryPointsTotal = 10,
        )
        val fakePlayerTwo = fakePlayerData.copy(name = "Teszt Játékos2", colour = "BLUE", victoryPointsTotal = 10)
        val fakePlayerThree = fakePlayerData.copy(name = "Teszt Játékos3", colour = "GREEN", victoryPointsTotal = 3)
        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData,
                "test_player2" to fakePlayerTwo,
                "test_player3" to fakePlayerThree),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = PodiumScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId
        )
        val firstPlace = viewModel._uiPlayers.value.filter { it.placement == 1 }
        assertEquals(2,firstPlace.size)
        assertEquals("Teszt Játékos", firstPlace[0].playerName)
        assertEquals("Teszt Játékos2", firstPlace[1].playerName)
        val thirdPlace = viewModel._uiPlayers.value.filter { it.placement == 3 }
        assertEquals(1,thirdPlace.size)
        assertEquals("Teszt Játékos3", thirdPlace[0].playerName)
    }

}