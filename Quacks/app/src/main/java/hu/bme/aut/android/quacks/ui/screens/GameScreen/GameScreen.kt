package hu.bme.aut.android.quacks.ui.screens.GameScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Death.DeathScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Podium.PodiumScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Podium.PodiumScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Pulling.CauldronScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Rewards.RewardsScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop.RubieShopScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.RubieShop.RubieShopScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop.ShopScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Shop.ShopScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory.VictoryScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory.VictoryScreenViewModel
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop.VictoryShopScreen
import hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.VictoryShop.VictoryShopScreenViewModel

@Composable
fun GameScreen( continueButton: ()-> Unit, roomId: String, viewModel: GameViewModel = viewModel(key = roomId){ GameViewModel(roomId = roomId) }){

    val state by viewModel._uiRoomState.collectAsState()

    when(state.status){
        "PULLING" -> {
             val cauldronViewModel = viewModel(key = state.round.toString()) {
                CauldronScreenViewModel(roomId = roomId, onScreenSwitch = {viewModel.gameState=it}, previousPullState = viewModel.gameState, playerId = viewModel.playerId)
            }
            CauldronScreen(viewModel = cauldronViewModel)
        }
        "REWARDS" -> {
            val rewardsViewModel: RewardsScreenViewModel = viewModel(key = state.round.toString()) {
                RewardsScreenViewModel(roomId = roomId, gameState = viewModel.gameState, playerId = viewModel.playerId, onScreenSwitch = {viewModel.gameState=it})
            }
            RewardsScreen(viewModel = rewardsViewModel)
        }
        "DEATH" -> {
            val deathScreenViewModel: DeathScreenViewModel = viewModel(key = state.round.toString()) {
                DeathScreenViewModel(roomId = roomId, localGameState = viewModel.gameState, playerId = viewModel.playerId)
            }
            DeathScreen(viewModel= deathScreenViewModel)
        }
        "SHOP" -> {
            val shopViewModel: ShopScreenViewModel = viewModel(key = state.round.toString()) {
                ShopScreenViewModel(roomId = roomId, gameState = viewModel.gameState, playerId = viewModel.playerId)
            }
            ShopScreen(viewModel = shopViewModel)
        }
        "VICTORY" -> {
            val victoryScreenViewModel: VictoryScreenViewModel = viewModel(key = state.round.toString()) {
                VictoryScreenViewModel(roomId = roomId, playerId = viewModel.playerId)
            }
                VictoryScreen(viewModel = victoryScreenViewModel)
        }
        "RUBIESHOP" -> {
            val rubieShopViewModel: RubieShopScreenViewModel = viewModel(key = state.round.toString()) {
                RubieShopScreenViewModel(roomId = roomId, playerId = viewModel.playerId)
            }
            RubieShopScreen(rubieShopViewModel)
        }
        "VICTORYSHOP" -> {
            val victoryShopViewModel: VictoryShopScreenViewModel = viewModel(key = state.round.toString()) {
                VictoryShopScreenViewModel(roomId = roomId, localGameState = viewModel.gameState, playerId = viewModel.playerId)
            }
            VictoryShopScreen(victoryShopViewModel)
        }
        "PODIUM" -> {
            val viewModel: PodiumScreenViewModel = viewModel(key = state.round.toString()) {
                PodiumScreenViewModel(roomId = roomId, playerId = viewModel.playerId)
            }
            PodiumScreen(viewModel = viewModel, continueButton = continueButton)
        }
    }
}

