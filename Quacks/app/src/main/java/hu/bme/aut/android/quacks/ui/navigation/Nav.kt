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
                IngredientsScreen(back = {backStack.removeLastOrNull()}, continueButton = {config -> backStack.add(Screen.LobbyHost(config))})
            }
            entry<Screen.LobbyHost> { screen ->
                LobbyScreen(backButton = {backStack.removeLastOrNull()}, continueButton = {roomId -> }, isHost = true, config = screen.config)
            }
            entry<Screen.LobbyJoining> {
                LobbyScreen(backButton = {backStack.removeLastOrNull()}, continueButton = {})
            }
            entry<Screen.inLobby>{roomId ->

            }
            entry<Screen.GameScreen> { roomId ->

            }
        }
    )
}