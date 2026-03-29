package hu.bme.aut.android.quacks.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

interface Screen : NavKey {

    @Serializable
    data object Menu : Screen

    @Serializable
    data object Rules : Screen

    @Serializable
    data object Cauldron : Screen

    @Serializable
    data object Rewards : Screen

    @Serializable
    data object Explosion : Screen




}