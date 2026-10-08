package hu.bme.aut.android.quacks.data.gamemodel.phases.rewards

import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.DisplayChoice
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState

data class RewardsState(
    val pendingChoices: List<List<DisplayChoice<RewardsState>>>? = null,
    val butterflyRewards: List<EvaluationReward> = emptyList(),
    val spiderRewards: List<EvaluationReward> = emptyList(),
    val ghostRewards: List<EvaluationReward> = emptyList(),
    val localGameState: LocalGameState
)