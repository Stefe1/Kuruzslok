package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset2

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.MushroomRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SkullRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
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
class MushroomRuleSet2Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: MushroomRuleSet2
    private lateinit var testIngredient: Mushroom
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: CauldronScreenViewModel

    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

        testIngredient = Mushroom(value = 1)
        testIngredientRule = MushroomRuleSet2()

        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(
                IngredientEntity(type = "Pumpkin", value = 1),
            )
        )

        val fakeRoom = Room(
            status = "PULLING",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = "some_other_id",
            gameConfig = GameConfig(skullSet = "SET_2")
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    @Test
    fun placeMushroomFromBankTest() = runTest {
        val updatedGameState = testIngredientRule.execute(LocalGameState(cauldron = BoardFactory.generateEmptyBoard()), testIngredient)


        assertNotNull(updatedGameState.pendingChoices)
        assertEquals(2, updatedGameState.pendingChoices!!.size)
        val keepChoice = updatedGameState.pendingChoices!![1]
        val previousGameState = keepChoice.onClick(updatedGameState)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = previousGameState
        )
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        val finalGameState= viewModel.uiState.value
        assertEquals(1, finalGameState.mushroomBank.mushroomsInTheBank.size)
        assertNotNull(finalGameState.pendingChoices)
        assertEquals(2, finalGameState.pendingChoices!!.size)
        val placeChoice = finalGameState.pendingChoices[0]
        viewModel.applyPopUpChoice(placeChoice.onClick)
        val gameStateAfterPopup= viewModel.uiState.value

        assertEquals(0, gameStateAfterPopup.mushroomBank.mushroomsInTheBank.size)
        assertEquals(null, gameStateAfterPopup.pendingChoices)
        assertEquals(2, gameStateAfterPopup.currentPosition)
        assertTrue(gameStateAfterPopup.cauldron[gameStateAfterPopup.currentPosition].ingredient is Mushroom)
    }

    @Test
    fun initiallyPlaceMushroomTest() = runTest {
        val updatedGameState = testIngredientRule.execute(LocalGameState(cauldron = BoardFactory.generateEmptyBoard()), testIngredient)


        assertNotNull(updatedGameState.pendingChoices)
        assertEquals(2, updatedGameState.pendingChoices!!.size)
        val keepChoice = updatedGameState.pendingChoices.first()
        val finalGameState = keepChoice.onClick(updatedGameState)

        assertEquals(0, finalGameState.mushroomBank.mushroomsInTheBank.size)
        assertEquals(1, finalGameState.currentPosition)
        assertTrue(finalGameState.cauldron[finalGameState.currentPosition].ingredient is Mushroom)

    }

    @Test
    fun keepBothTimesTest() = runTest {
        val updatedGameState = testIngredientRule.execute(LocalGameState(cauldron = BoardFactory.generateEmptyBoard()), testIngredient)


        assertNotNull(updatedGameState.pendingChoices)
        assertEquals(2, updatedGameState.pendingChoices!!.size)
        val keepChoice = updatedGameState.pendingChoices!![1]
        val previousGameState = keepChoice.onClick(updatedGameState)

        viewModel = CauldronScreenViewModel(
            repository = mockRepository,
            roomId = testRoomId,
            playerId = testPlayerId,
            onScreenSwitch = {},
            previousPullState = previousGameState
        )
        viewModel.drawIngredient()
        viewModel.placeIngredient()
        val finalGameState= viewModel.uiState.value
        assertEquals(1, finalGameState.mushroomBank.mushroomsInTheBank.size)
        assertNotNull(finalGameState.pendingChoices)
        assertEquals(2, finalGameState.pendingChoices!!.size)
        val finalKeepChoice = finalGameState.pendingChoices[1]
        viewModel.applyPopUpChoice(finalKeepChoice.onClick)
        val gameStateAfterPopup= viewModel.uiState.value

        assertEquals(1, gameStateAfterPopup.mushroomBank.mushroomsInTheBank.size)
        assertEquals(null, gameStateAfterPopup.pendingChoices)
        assertEquals(1, gameStateAfterPopup.currentPosition)
        assertTrue(gameStateAfterPopup.cauldron[gameStateAfterPopup.currentPosition].ingredient is Pumpkin)
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }

    }
}