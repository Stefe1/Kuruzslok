package hu.bme.aut.android.quacks.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

interface Screen : NavKey {

    @Serializable
    data object Menu : Screen

    @Serializable
    data object Rules : Screen

    @Serializable
    data class Cauldron (val roomId: String) : Screen

    @Serializable
    data class Rewards (val roomId: String) : Screen

    @Serializable
    data class Explosion (val roomId: String) : Screen

    @Serializable
    data object LobbyHost : Screen

    @Serializable
    data object LobbyJoining : Screen


}