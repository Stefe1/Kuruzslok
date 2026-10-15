package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.podium.PlayerPodiumData
import kotlin.collections.listOf
import kotlin.random.Random
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset

@Composable
fun PodiumBoard(players: List<PlayerPodiumData>, fontSize: Int = 10) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val boardWidth = maxWidth
        val boardHeight = maxHeight

        Image(
            painter = painterResource(id = R.drawable.podium_board),
            contentDescription = "Board Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        val fixedPositions = listOf(
            Offset(0.22f, 0.26f),
            Offset(0.58f, 0.25f),
            Offset(0.20f, 0.50f),
            Offset(0.54f, 0.49f)
        )

        val playerOffsets = remember(players) {
            players.associateWith { Random.nextDouble(0.00, 0.05).toFloat() }
        }

        val portraitWidth = boardWidth * 0.25f
        val portraitHeight = boardHeight * 0.22f

        fixedPositions.forEachIndexed { index, position ->
            if (index < players.size) {
                val player = players[index]
                val randomYOffset = playerOffsets[player] ?: 0f

                Box(
                    modifier = Modifier
                        .offset(
                            x = boardWidth * position.x,
                            y = boardHeight * position.y
                        )
                        .size(width = portraitWidth, height = portraitHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Portrait(
                        modifier = Modifier.fillMaxSize(),
                        colour = player.playerColour,
                        placementNumber = player.placement,
                        playerName = player.playerName,
                        fontSize = fontSize
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PodiumBoardPreview() {
    PodiumBoard(players = listOf(
        PlayerPodiumData(playerName = "Player1", playerColour = "Blue", totalVictoryPoint = 35, placement = 1),
        PlayerPodiumData(playerName = "Player2", playerColour = "Red", totalVictoryPoint = 30, placement = 2),
        // Ha kikommentezed a 3-as és 4-es játékost, látni fogod, hogy az 1-es és 2-es a helyén marad!
        PlayerPodiumData(playerName = "Player3", playerColour = "Green", totalVictoryPoint = 25, placement = 3),
        PlayerPodiumData(playerName = "Player4", playerColour = "Yellow", totalVictoryPoint = 15, placement = 4)
    ))
}