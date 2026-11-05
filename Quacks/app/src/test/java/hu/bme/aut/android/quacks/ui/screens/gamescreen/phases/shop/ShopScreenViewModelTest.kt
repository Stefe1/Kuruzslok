package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.shop

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.factory.BoardFactory
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop.ShopScreenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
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
class ShopScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockRepository: GameRepository
    private lateinit var viewModel: ShopScreenViewModel
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)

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

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        val localGameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(cauldron),
            currentPosition = 4
        )
        viewModel= ShopScreenViewModel(repository = mockRepository, gameState = localGameState, roomId = testRoomId, playerId = testPlayerId)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    @Test
    fun initializeShopInventoryTest() = runTest {


        val shopInventory = viewModel.uiState.value.shopInventory

        assertEquals(5, viewModel.uiState.value.budget)
        assertNotNull(shopInventory)
        assertEquals(5, shopInventory.size)
        assertEquals(3, shopInventory[0].shoppingItems.size)
        assertEquals("mushroom", shopInventory[0].name)
        assertEquals(1, shopInventory[0].set)
    }

    @Test
    fun switchIngredientTest() = runTest {
        viewModel.increaseListIndex()
        val ingredient = viewModel.uiState.value.shopInventory[viewModel.uiState.value.uiIndex]
        assertEquals(1, ingredient.shoppingItems.size)
        assertEquals("pumpkin", ingredient.name)
        assertEquals(1, ingredient.set)
    }

    @Test
    fun switchIngredientVarietyTest() = runTest {
        viewModel.increaseVarietyIndex()
        val ingredient = viewModel.uiState.value.shopInventory[viewModel.uiState.value.uiIndex]
        assertTrue( ingredient.shoppingItems[viewModel.uiState.value.uiVarietyIndex].ingredient is Mushroom)
        assertEquals(2, ingredient.shoppingItems[viewModel.uiState.value.uiVarietyIndex].ingredient.value)
        assertEquals(10, ingredient.shoppingItems[viewModel.uiState.value.uiVarietyIndex].cost)
    }

    @Test
    fun buyWithNotEnoughBudgetTest() = runTest {

        viewModel.purchaseIngredient()
        verify(exactly = 0) {
            mockRepository.addIngredientToMasterBag(
                roomId = testRoomId,
                playerId = testPlayerId,
                newIngredient = any()
            )

        }

    }

    @Test
    fun buyWithEnoughBudgetTest() = runTest {
        viewModel.increaseListIndex()
        viewModel.purchaseIngredient()
        verify(exactly = 1) {
            mockRepository.addIngredientToMasterBag(
                roomId = testRoomId,
                playerId = testPlayerId,
                newIngredient = any()
            )

        }
    }

    @Test
    fun skipIfOnVictoryEvalPath() = runTest {
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
            cauldron = listOf(),
            evalRoute = "VICTORY"
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
            hostId = testPlayerId,
            gameConfig = GameConfig()
        )

        every { mockRepository.observeRoom(testRoomId) } returns flowOf(fakeRoom)

        val localGameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(fakePlayerData.cauldron),
            currentPosition = 4
        )
        viewModel= ShopScreenViewModel(repository = mockRepository, gameState = localGameState, roomId = testRoomId, playerId = testPlayerId)
        verify(exactly = 1) {
            mockRepository.updatePlayerStatus(testRoomId, testPlayerId, true)
        }
    }
}