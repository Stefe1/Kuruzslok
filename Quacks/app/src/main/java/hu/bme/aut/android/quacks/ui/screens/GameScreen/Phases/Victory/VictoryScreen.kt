package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.display.RatDirection
import hu.bme.aut.android.quacks.ui.components.DisplayRats
import hu.bme.aut.android.quacks.ui.components.RoundCounter
import hu.bme.aut.android.quacks.ui.components.VictoryPoint

@Composable
fun VictoryScreen(
    modifier: Modifier = Modifier,
    viewModel: VictoryScreenViewModel
) {
    val players by viewModel.playerUi.collectAsState()

    val ratMap = viewModel.ratMap


    val currentRound by viewModel.roundCounter.collectAsState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.victory_road_without_rats),
            contentDescription = "Victory Board Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        val positions = getTrackPositions()
        val positionsMap = positions.toMap()

        val tileWidth = maxWidth * 0.045f
        val tileHeight = maxHeight * 0.09f
        val fontSize = (maxWidth.value * 0.030f).toInt()

        positions.forEach { (points, offsetRatio) ->

            val offsetX = (maxWidth * offsetRatio.x) - (tileWidth / 2)
            val offsetY = (maxHeight * offsetRatio.y) - (tileHeight / 2)

            val playersOnThisTile = players.values.filter { it.totalVictoryPoint+it.thisRoundVictoryPoint == points }.toList().map { it.playerColour }

            VictoryPoint(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(width = tileWidth, height = tileHeight),
                victoryPoint = points,
                fontSize = fontSize,
                players = playersOnThisTile
            )


            val ratDirection = ratMap[points]
            if (ratDirection != null) {
                val prevOffsetRatio = positionsMap[points - 1]
                if (prevOffsetRatio != null) {

                    val midX = (maxWidth * ((offsetRatio.x + prevOffsetRatio.x) / 2f)) - (tileWidth / 2f)
                    val midY = (maxHeight * ((offsetRatio.y + prevOffsetRatio.y) / 2f)) - (tileHeight / 2f)

                    var ratX = midX
                    var ratY = midY

                    when (ratDirection) {
                        RatDirection.UP -> {
                            ratX += (tileWidth * 0.25f)
                            ratY += (tileHeight * 0.45f)
                        }
                        RatDirection.DOWN -> {
                            ratX -= (tileWidth * 0.25f)
                            ratY -= (tileHeight * 0.45f)
                        }
                        RatDirection.LEFT -> {
                            ratX += (tileWidth * 0.45f)
                            ratY += (tileHeight * 0.1f) - 10.dp
                        }
                        RatDirection.RIGHT -> {
                            ratX -= (tileWidth * 0.45f)
                            ratY += (tileHeight * 0.1f) - 10.dp
                        }
                    }

                    DisplayRats(
                        modifier = Modifier
                            .offset(x = ratX, y = ratY)
                            .size(width = tileWidth, height = tileHeight),
                        direction = ratDirection
                    )
                }
            }
        }

        val lanternPositions = getLanternWickPositions()

        if (currentRound in 1..9) {
            val offsetRatio = lanternPositions[currentRound - 1]

            val flameWidth = maxWidth * 0.035f
            val flameHeight = maxHeight * 0.08f

            val offsetX = (maxWidth * offsetRatio.x) - (flameWidth / 2)
            val offsetY = (maxHeight * offsetRatio.y) - (flameHeight / 2)

            RoundCounter(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(width = flameWidth, height = flameHeight),
                roundCounter = currentRound,fontSize=150
            )
        }
    }
}

private fun getTrackPositions(): List<Pair<Int, Offset>> {
    val positions = mutableListOf<Pair<Int, Offset>>()

    positions.add(1 to Offset(0.03f, 0.95f))

    for (i in 0..9) {
        val progress = i / 9f
        positions.add((2 + i) to Offset(0.03f, 0.86f - (progress * 0.81f)))
    }
    for (i in 0..14) {
        val progress = i / 14f
        positions.add((12 + i) to Offset(0.09f + (progress * 0.88f), 0.05f))
    }
    for (i in 0..9) {
        val progress = i / 9f
        positions.add((27 + i) to Offset(0.97f, 0.14f + (progress * 0.81f)))
    }
    for (i in 0..13) {
        val progress = i / 13f
        positions.add((37 + i) to Offset(0.91f - (progress * 0.82f), 0.95f))
    }

    return positions
}

private fun getLanternWickPositions(): List<Offset> {
    return listOf(
        Offset(0.250f, 0.200f),//Offset(0.250f, 0.205f)
        Offset(0.314f, 0.360f),//Offset(0.368f, 0.44f)
        Offset(0.385f, 0.200f),
        Offset(0.452f, 0.360f),
        Offset(0.520f, 0.195f),
        Offset(0.587f, 0.360f),
        Offset(0.655f, 0.190f),
        Offset(0.722f, 0.355f),
        Offset(0.790f, 0.190f)
    )
}