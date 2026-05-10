package hu.bme.aut.android.quacks.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import hu.bme.aut.android.quacks.ui.screens.Ingredients.IngredientsScreen
import hu.bme.aut.android.quacks.ui.screens.Menu.MenuScreen
import hu.bme.aut.android.quacks.ui.screens.lobby.LobbyScreen


@Composable
fun Nav(){

    val backStack = rememberNavBackStack(Screen.Menu)

    NavDisplay(



        modifier = Modifier,
        backStack = backStack,
        entryProvider  = entryProvider{
            entry<Screen.Menu> {
                MenuScreen(singlePlayer = {backStack.add(Screen.Rules)}, multiPlayer = {backStack.add(Screen.LobbyJoining)})
            }
            entry<Screen.Rules> {
                IngredientsScreen(back = {backStack.removeLastOrNull()}, continueButton = {backStack.add(Screen.LobbyHost)})
            }
            entry<Screen.LobbyHost> {
                LobbyScreen(backButton = {backStack.removeLastOrNull()}, continueButton = {}, isHost = true)
            }
            entry<Screen.LobbyJoining> {
                LobbyScreen(backButton = {backStack.removeLastOrNull()}, continueButton = {})
            }
            entry<Screen.Cauldron> { roomId ->

            }

            entry<Screen.Rewards> { roomId ->

            }
            entry<Screen.Explosion> { roomId ->

            }
        }
    )
}