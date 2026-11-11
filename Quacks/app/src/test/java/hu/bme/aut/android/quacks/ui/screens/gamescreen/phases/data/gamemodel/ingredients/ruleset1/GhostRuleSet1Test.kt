package hu.bme.aut.android.quacks.ui.screens.gamescreen.phases.data.gamemodel.ingredients.ruleset1

import com.google.android.play.integrity.internal.m
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.GhostRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SpiderRuleSet1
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
class GhostRuleSet1Test {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var testIngredientRule: GhostRuleSet1
    private lateinit var testIngredient: Ghost

    private lateinit var mockRepository: GameRepository
    private val testRoomId = "test_room"
    private val testPlayerId = "test_player"


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = mockk(relaxed = true)
        testIngredient = Ghost(value = 1)
        testIngredientRule = GhostRuleSet1()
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
    fun placeOneGhostTest() = runTest {
        val gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        val updatedGameState = testIngredientRule.execute(gameState, testIngredient)
        assertEquals(1, updatedGameState.currentPosition)
        val cauldron = updatedGameState.cauldron
        assertNotNull( cauldron[updatedGameState.currentPosition].ingredient)
        assertNotNull(updatedGameState.evalFunctions)

        val rewardState= testIngredientRule.evaluateAtEnd(updatedGameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState)
        )
        assertEquals(1, rewardState.ghostRewards.size)
        assertEquals(1, rewardState.ghostRewards[0].count)

        verify(exactly = 1) {
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 1)
        }
    }

    @Test
    fun placeTwoGhostTest() = runTest {
        var gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        for (i in 1..3) {
            gameState = testIngredientRule.execute(gameState, testIngredient)
        }
        assertEquals(3, gameState.currentPosition)
        val cauldron = gameState.cauldron
        assertNotNull( cauldron[gameState.currentPosition].ingredient)
        assertNotNull(gameState.evalFunctions)
        assertEquals(1, gameState.evalFunctions.size)

        val rewardState= testIngredientRule.evaluateAtEnd(gameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState)
        )
        assertEquals(2, rewardState.ghostRewards.size)
    }

    @Test
    fun placeThreeGhostTest() = runTest {
        var gameState = LocalGameState(
            cauldron = BoardFactory.generateEmptyBoard(),
        )
        for (i in 1..3) {
            gameState = testIngredientRule.execute(gameState, testIngredient)
        }
        assertEquals(3, gameState.currentPosition)
        val cauldron = gameState.cauldron
        assertNotNull( cauldron[gameState.currentPosition].ingredient)
        assertNotNull(gameState.evalFunctions)
        assertEquals(1, gameState.evalFunctions.size)

        val rewardState= testIngredientRule.evaluateAtEnd(gameState, testIngredient, mockRepository, testRoomId, testPlayerId, mapOf(),
            RewardsState(localGameState = gameState)
        )
        assertEquals(2, rewardState.ghostRewards.size)

        verify(exactly = 1) {
            mockRepository.addVictoryPoints(testRoomId, testPlayerId, 2)
            mockRepository.addStartingPosition(testRoomId, testPlayerId, 1)
        }
    }

}