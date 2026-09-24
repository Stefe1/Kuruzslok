package hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1

import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.EvaluateRule
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.RewardsState
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShopItem
import hu.bme.aut.android.quacks.data.gamemodel.phases.shopping.ShoppingList
import kotlin.math.min

class ButterflyRuleSet1 : EvaluateRule<Butterfly> {

    // 1. LERAKÁS: Ugyanaz a csoportosított logika, mint a Póknál és a Szellemnél
    override fun execute(currentState: LocalGameState, ingredient: Butterfly): LocalGameState {
        val maxIndex = currentState.cauldron.lastIndex
        val newPosition = min(currentState.currentPosition + ingredient.value, maxIndex)

        val newCauldron = currentState.cauldron.mapIndexed { index, field ->
            if (index == newPosition) field.copy(ingredient = ingredient) else field
        }

        // Csak egyszer kerüljön be az értékelendők közé
        val alreadyHasButterfly = currentState.evalFunctions.any { it is Butterfly }
        val newEvalFunctions = if (alreadyHasButterfly) currentState.evalFunctions else currentState.evalFunctions + ingredient

        return currentState.copy(
            currentPosition = newPosition,
            cauldron = newCauldron,
            evalFunctions = newEvalFunctions
        )
    }

    // 2. KÖR VÉGI KIÉRTÉKELÉS
    override fun evaluateAtEnd(
        state: LocalGameState,
        ingredient: Butterfly,
        repository: GameRepository,
        roomId: String,
        playerId: String,
        allPlayers: Map<String, PlayerData>,
        currentRewards: RewardsState
    ): RewardsState {

        val myButterflyCount = state.cauldron.mapNotNull { it.ingredient }.count { it is Butterfly }

        if (myButterflyCount == 0) return currentRewards // Nincs lepke, nincs jutalom

        var dropletToAdd = 0
        var rubiesToAdd = 0

        val sortedPlayerIds = allPlayers.keys.sorted()
        val myIndex = sortedPlayerIds.indexOf(playerId)
        val playerCount = allPlayers.size

        if (playerCount <= 2) {

            val opponentId = sortedPlayerIds.firstOrNull { it != playerId }
            val opponentButterflies = if (opponentId != null) allPlayers[opponentId]?.blackChips ?: 0 else 0

            if (myButterflyCount > opponentButterflies) {
                dropletToAdd = 1
                rubiesToAdd = 1
            } else if (myButterflyCount == opponentButterflies) {
                dropletToAdd = 1
            }

        } else {
            val leftId = sortedPlayerIds[(myIndex - 1 + playerCount) % playerCount]
            val rightId = sortedPlayerIds[(myIndex + 1) % playerCount]

            val leftButterflies = allPlayers[leftId]?.blackChips ?: 0
            val rightButterflies = allPlayers[rightId]?.blackChips ?: 0

            val beatsLeft = myButterflyCount > leftButterflies
            val beatsRight = myButterflyCount > rightButterflies

            if (beatsLeft && beatsRight) {
                dropletToAdd = 1
                rubiesToAdd = 1
            } else if (beatsLeft || beatsRight) {
                dropletToAdd = 1
            }
        }

        if (dropletToAdd > 0) repository.addStartingPosition(roomId, playerId, dropletToAdd)
        if (rubiesToAdd > 0) repository.addRubies(roomId, playerId, rubiesToAdd)

        val newRewards = mutableListOf<EvaluationReward>()

        if (dropletToAdd > 0) newRewards.add(
            EvaluationReward(
                count = dropletToAdd,
                iconId = R.drawable.rewards_starting_position
            )
        )
        if (rubiesToAdd > 0) newRewards.add(
            EvaluationReward(
                count = rubiesToAdd,
                iconId = R.drawable.rubint_nagy
            )
        )

        return currentRewards.copy(
            butterflyRewards = currentRewards.butterflyRewards + newRewards
        )
    }

    override fun getShopItems(): ShoppingList {
        return ShoppingList(name = "butterfly", set = "set_1", shoppingItems = listOf(
            ShopItem(ingredient = Butterfly(value = 1), cost = 10)
        ))
    }

}

