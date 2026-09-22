package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
import hu.bme.aut.android.quacks.ui.components.VictoryPoint

@Composable
fun VictoryBoard(
    modifier: Modifier = Modifier,
    playerScores: Map<Color, Int> = emptyMap()
) {
    val playersByScore = playerScores.entries.groupBy({ it.value }, { it.key })

    val ratMap = mapOf(
        2 to RatDirection.LEFT,
        5 to RatDirection.LEFT,
        9 to RatDirection.LEFT,
        11 to RatDirection.LEFT,
        14 to RatDirection.UP,
        17 to RatDirection.UP,
        19 to RatDirection.UP,
        21 to RatDirection.UP,
        23 to RatDirection.UP,
        25 to RatDirection.UP,
        27 to RatDirection.RIGHT,
        30 to RatDirection.RIGHT,
        34 to RatDirection.RIGHT,
        38 to RatDirection.DOWN,
        40 to RatDirection.DOWN,
        42 to RatDirection.DOWN,
        44 to RatDirection.DOWN,
        46 to RatDirection.DOWN,
        48 to RatDirection.DOWN,
        50 to RatDirection.DOWN
    )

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

            val playersOnThisTile = playersByScore[points] ?: emptyList()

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

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape"
)
@Composable
fun VictoryBoardPreview() {
    VictoryBoard(
        playerScores = mapOf(
            Color.Blue to 20,
            Color.Red to 20,
            Color.Yellow to 36,
            Color.Green to 45
        )
    )
}