package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.pulling

import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class CauldronScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel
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
    fun drawIngredientTest() = runTest {

        val testIngredient = IngredientEntity(type = "Mushroom", value = 1)

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient)
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )

        advanceUntilIdle()

        var currentState = viewModel.uiState.value
        assertEquals(1, currentState.currentBag.size)

        viewModel.drawIngredient()

        currentState = viewModel.uiState.value

        assertEquals(0, currentState.currentBag.size)

        assertNotNull(currentState.selectedIngredient)

        assertEquals("Mushroom", IngredientConverter.createIngredientEntity(currentState.selectedIngredient!!, value = currentState.selectedIngredient.value).type)
        assertEquals(1, currentState.selectedIngredient.value)
    }

    @Test
    fun placeIngredientTest() = runTest{
        val testIngredient = IngredientEntity(type = "Mushroom", value = 1)

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(testIngredient)
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        val currentState = viewModel.uiState.value
        val lastField = currentState.cauldron[1]
        assertNotNull(lastField.ingredient)
        val ingredient = lastField.ingredient
        val ingredientEntity = IngredientConverter.createIngredientEntity(ingredient!!, value = ingredient.value)
        assertEquals("Mushroom", ingredientEntity.type)
        assertEquals(1, ingredientEntity.value)
        assertEquals(true, currentState.pendingChoices.isNullOrEmpty())
    }

    @Test
    fun explosionTest() = runTest{

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "White", value = 3),
                IngredientEntity(type = "White", value = 3),
                IngredientEntity(type = "White", value = 3)
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        var exploded= viewModel.uiState.value.exploded
        assertEquals(false, exploded)
        verify(exactly = 0) {
            mockRepository.updatePlayerStatus(
                roomId = testRoomId,
                playerId = testPlayerId,
                isReady = true
            )
        }

        viewModel.drawIngredient()
        viewModel.placeIngredient()
        exploded = viewModel.uiState.value.exploded
        assertEquals(false, exploded)
        verify(exactly = 0) {
            mockRepository.updatePlayerStatus(
                roomId = testRoomId,
                playerId = testPlayerId,
                isReady = true
            )
        }

        viewModel.drawIngredient()
        viewModel.placeIngredient()
        exploded = viewModel.uiState.value.exploded
        assertEquals(true, exploded)
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(
                roomId = testRoomId,
                playerId = testPlayerId,
                isReady = true
            )
        }
    }

    @Test
    fun useFlaskTest() = runTest{
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "White", value = 3),
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
        viewModel.drawIngredient()
        assertNotNull(viewModel.uiState.value.selectedIngredient)
        viewModel.putBackIngredient()
        val currentState = viewModel.uiState.value
        assertEquals(1, currentState.currentBag.size)
        assertEquals(false, currentState.hasFlask)
        assertEquals(null, currentState.selectedIngredient)

    }

    @Test
    fun useEmptyFlaskTest() = runTest{
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "White", value = 3),
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
        viewModel.drawIngredient()
        assertNotNull(viewModel.uiState.value.selectedIngredient)
        viewModel.putBackIngredient()
        var currentState = viewModel.uiState.value
        assertEquals(1, currentState.currentBag.size)
        assertEquals(false, currentState.hasFlask)
        assertEquals(null, currentState.selectedIngredient)

        viewModel.drawIngredient()
        assertNotNull(viewModel.uiState.value.selectedIngredient)
        viewModel.putBackIngredient()
        currentState = viewModel.uiState.value
        assertEquals(0, currentState.currentBag.size)
        assertEquals(false, currentState.hasFlask)
        assertNotNull(null, currentState.selectedIngredient)

    }

    @Test
    fun endRoundTest() = runTest{
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "White", value = 1),
                IngredientEntity(type = "Mushroom", value = 4)
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        viewModel.drawIngredient()
        viewModel.placeIngredient()


        verify(exactly = 0) {
            mockRepository.updatePlayerVictoryPointsThisRound(
                roomId = testRoomId,
                playerId = testPlayerId,
                victoryPoints = 1
            )

            mockRepository.addRubies(
                roomId = testRoomId,
                playerId = testPlayerId,
                amountToAdd = 1
            )
        }
        verify(exactly = 1) {
            mockRepository.updateBlackChips(testRoomId, testPlayerId, 0)
        }
    }
}