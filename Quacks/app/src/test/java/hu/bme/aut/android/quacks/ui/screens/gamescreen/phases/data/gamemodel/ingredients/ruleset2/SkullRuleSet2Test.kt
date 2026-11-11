package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SkullSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SkullRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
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
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SkullRuleSet2Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: SkullRuleSet2
    private lateinit var testIngredient: Skull
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel

    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        testIngredient = Skull(value = 4)
        testIngredientRule = SkullRuleSet2()

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "White", value = 3),
                IngredientEntity(type = "White", value = 3),
                IngredientEntity(type = "White", value = 3),
                )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig(skullSet = "SET_2")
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
    fun protectFromExplosionTest() = runTest {
        viewModel.placeIngredient(testIngredient)
        val updatedGameState = viewModel.uiState.value
        assertEquals(4, updatedGameState.optionalVariables["PROTECTION"])

        while (viewModel.uiState.value.currentBag.isNotEmpty()){
            viewModel.drawIngredient()
            viewModel.placeIngredient()
        }
        val finalGameState= viewModel.uiState.value
        assertEquals(1, finalGameState.optionalVariables["PROTECTION"])
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }

        val deathViewModel = DeathScreenViewModel(repository = mockRepository, roomId = testRoomId, localGameState = finalGameState, playerId = testPlayerId)
        verify(exactly = 2) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }
    }

    @Test
    fun explosionTest() = runTest {
        val weakerIngredient = Skull(value = 1)
        viewModel.placeIngredient(weakerIngredient)
        val updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.optionalVariables["PROTECTION"])

        while (viewModel.uiState.value.currentBag.isNotEmpty()){
            viewModel.drawIngredient()
            viewModel.placeIngredient()
        }
        val finalGameState= viewModel.uiState.value
        assertEquals(0, finalGameState.optionalVariables["PROTECTION"])
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }

        val deathViewModel = DeathScreenViewModel(repository = mockRepository, roomId = testRoomId, localGameState = finalGameState, playerId = testPlayerId)
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }
    }
}