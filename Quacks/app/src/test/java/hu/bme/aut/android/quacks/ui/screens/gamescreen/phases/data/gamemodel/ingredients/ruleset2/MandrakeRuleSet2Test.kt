package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MandrakeRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.MandrakeRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import io.mockk.every
import io.mockk.mockk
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
class MandrakeRuleSet2Test {
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredient: Mandrake
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel

    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        testIngredient = Mandrake(value = 1)

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "Pumpkin", value = 1),
                IngredientEntity(type = "Pumpkin", value = 1)
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig(mandrakeSet = "SET_2")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = LocalGameState()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeMandrakeTest() = runTest {

        viewModel.placeIngredient(testIngredient)
        var updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.currentPosition)
        assertEquals(2, updatedGameState.multiplier)
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        updatedGameState = viewModel.uiState.value
        assertEquals(3, updatedGameState.currentPosition)
        assertEquals(1, updatedGameState.multiplier)

        viewModel.drawIngredient()
        viewModel.placeIngredient()
        updatedGameState = viewModel.uiState.value
        assertEquals(4, updatedGameState.currentPosition)
        assertEquals(1, updatedGameState.multiplier)
    }

    @Test
    fun placeTwoMandrakeTest() = runTest {

        viewModel.placeIngredient(testIngredient)
        var updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.currentPosition)
        assertEquals(2, updatedGameState.multiplier)

        viewModel.placeIngredient(testIngredient)
        updatedGameState = viewModel.uiState.value
        assertEquals(3, updatedGameState.currentPosition)
        assertEquals(2, updatedGameState.multiplier)

        viewModel.drawIngredient()
        viewModel.placeIngredient()
        updatedGameState = viewModel.uiState.value
        assertEquals(5, updatedGameState.currentPosition)
        assertEquals(1, updatedGameState.multiplier)

        viewModel.drawIngredient()
        viewModel.placeIngredient()
        updatedGameState = viewModel.uiState.value
        assertEquals(6, updatedGameState.currentPosition)
        assertEquals(1, updatedGameState.multiplier)
    }




}