package hu.bme.aut.android.quacks.data.gamemodel.phases.podium

data class PlayerPodiumData(
    val playerColour: String = "",
    val playerName: String = "",
    val totalVictoryPoint: Int = 0,
    val placement: Int = 4,
)
