package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SkullSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory.VictoryScreenViewModel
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
class SkullRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: SkullSet1Rule
    private lateinit var testIngredient: Skull
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel

    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        testIngredient = Skull(value = 1)
        testIngredientRule = SkullSet1Rule()

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(IngredientEntity(type = "Pumpkin", value = 1))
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
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun placeAndChoosePlaceIngredientTest() = runTest {
        viewModel.placeIngredient(testIngredient)
        val updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assert( cauldron[updatedGameState.currentPosition].ingredient is Skull)
        assertNotNull(updatedGameState.pendingChoices)
        val placeIngredientChoice = updatedGameState.pendingChoices!!.first()
        viewModel.applyPopUpChoice(placeIngredientChoice.onClick)
        val finalState = viewModel.uiState.value

        assert(finalState.currentBag.isEmpty())
        assertEquals(2, finalState.currentPosition)
        assertNotNull(finalState.cauldron[finalState.currentPosition].ingredient is Pumpkin)
    }

    @Test
    fun placeAndChoosePutBackIngredientTest() = runTest {
        viewModel.placeIngredient(testIngredient)
        val updatedGameState = viewModel.uiState.value
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assert( cauldron[updatedGameState.currentPosition].ingredient is Skull)
        assertNotNull(updatedGameState.pendingChoices)
        val placeIngredientChoice = updatedGameState.pendingChoices!!.get(1)
        viewModel.applyPopUpChoice(placeIngredientChoice.onClick)
        val finalState = viewModel.uiState.value

        assertEquals(1, finalState.currentBag.size)
        assertEquals(1, finalState.currentPosition)
    }

    @Test
    fun placeWithoutAnymoreIngredientsTest() = runTest {
        viewModel.drawIngredient()
        viewModel.placeIngredient()

        viewModel.placeIngredient(testIngredient)
        val updatedGameState = viewModel.uiState.value
        assertEquals(2, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient is Skull)
        assert(updatedGameState.pendingChoices.isNullOrEmpty())

    }






}