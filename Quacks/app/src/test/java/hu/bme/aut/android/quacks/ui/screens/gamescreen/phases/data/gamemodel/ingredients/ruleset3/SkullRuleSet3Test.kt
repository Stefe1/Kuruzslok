package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SkullRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.SkullRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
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
class SkullRuleSet3Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel

    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)


        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "Skull", value = 1),
                IngredientEntity(type = "Skull", value = 4),
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig(skullSet = "SET_3")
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
    fun placeSkullOnARubyField() = runTest {
        for (i in 1..2){
            viewModel.drawIngredient()
            viewModel.placeIngredient()
        }

        val updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.optionalVariables["RUBIES"])
        verify(exactly = 1) {
            mockRepository.addRubies(testRoomId, testPlayerId, 1)
        }
    }

    @Test
    fun placeSkullOnANonRubyField() = runTest {
        viewModel.drawIngredient()
        viewModel.placeIngredient()

        val updatedGameState = viewModel.uiState.value
        assertEquals(0, updatedGameState.optionalVariables["RUBIES"])
        verify(exactly = 0) {
            mockRepository.addRubies(testRoomId, testPlayerId, any())
        }
    }


}