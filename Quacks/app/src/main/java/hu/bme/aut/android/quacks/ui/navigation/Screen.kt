package hu.bme.aut.android.quacks.ui.navigation

import androidx.navigation3.runtime.NavKey
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import kotlinx.serialization.Serializable

interface Screen : NavKey {

    @Serializable
    data object Menu : Screen

    @Serializable
    data object Rules : Screen

    @Serializable
    data class GameScreen (val roomId: String) : Screen

    @Serializable
    data class LobbyHost (val config: GameConfig) : Screen

    @Serializable
    data object LobbyJoining : Screen

    @Serializable
    data class inLobby (val roomId: String) : Screen
}