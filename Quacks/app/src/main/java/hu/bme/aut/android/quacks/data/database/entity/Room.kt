package hu.bme.aut.android.quacks.data.database.entity


data class Room(
    val hostId: String = "",
    val status: String = "IN_LOBBY",
    val round: Int = 1,
    val gameConfig: GameConfig = GameConfig(),
    val players: Map<String, PlayerData> = emptyMap()
)