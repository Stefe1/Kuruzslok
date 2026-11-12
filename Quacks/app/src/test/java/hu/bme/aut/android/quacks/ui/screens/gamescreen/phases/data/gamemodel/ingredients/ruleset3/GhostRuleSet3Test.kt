package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset3

import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.GhostRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.GhostRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.GhostRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.factory.BoardFactory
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
class GhostRuleSet3Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: GhostRuleSet3
    private lateinit var testIngredient: Ghost

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Ghost(value = 1)
        testIngredientRule = GhostRuleSet3()
        val fakePlayerData = PlayerData(
            name = "Teszt Játékos",
            ready = false,
            masterBag = listOf(),
        )

        val fakeRoom = Room(
            status = "REWARDS",
            players = mapOf(testPlayerId to fakePlayerData),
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
    fun ghostEvalTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateBoardFromUsedCauldron(
                listOf(
                    FieldEntity(fieldNumber = 1, IngredientEntity("Ghost", value = 1)),
                    FieldEntity(fieldNumber = 11, IngredientEntity("Ghost", value = 1)),
                    FieldEntity(fieldNumber = 27, IngredientEntity("Ghost", value = 1)),
                    FieldEntity(fieldNumber = 49, IngredientEntity("Ghost", value = 1)),
                    )
            ),
            currentPosition = 49,
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(50, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val rewardState= testIngredientRule.evaluateAtEnd(updatedGameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState)
        )
        assertEquals(1, rewardState.ghostRewards.size)
        assertEquals(9, rewardState.ghostRewards[0].count)

        verify(exactly = 1) {
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 9)
        }
    }

}