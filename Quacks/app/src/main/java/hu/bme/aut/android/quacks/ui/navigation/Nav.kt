package hu.bme.aut.android.quacks.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay





@Composable
fun Nav(){

    val backStack = rememberNavBackStack(Screen.Menu)

    NavDisplay(



        modifier = Modifier,
        backStack = backStack,
        entryProvider  = entryProvider{
            entry<Screen.Menu> {

            }
            entry<Screen.Rules> {

            }
            entry<Screen.Cauldron> {

            }
            entry<Screen.Menu> {

            }
            entry<Screen.Rewards> {

            }
            entry<Screen.Explosion> {

            }
        }
    )
}