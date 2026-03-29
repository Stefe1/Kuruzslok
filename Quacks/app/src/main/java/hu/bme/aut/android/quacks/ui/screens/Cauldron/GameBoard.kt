package hu.bme.aut.android.quacks.ui.screens.Cauldron

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.ui.components.Bubble

data class GridPosition(val xPercent: Float, val yPercent: Float)

// Ez a te fix "rácsod". A 0. indexű elem a 0-ás buborék, és így tovább.
val bubbleGridMap = listOf(
    // --- KÖZÉP (0) ---
    GridPosition(0.50f, 0.53f), // 0-ás buborék: Középen, picit lejjebb az üst mélysége miatt

    // --- ELSŐ KÖR (1-8) ---
    GridPosition(0.57f, 0.51f), // 1
    GridPosition(0.59f, 0.44f), // 2
    GridPosition(0.53f, 0.38f), // 3
    GridPosition(0.45f, 0.39f), // 4
    GridPosition(0.40f, 0.45f), // 5
    GridPosition(0.40f, 0.53f), // 6
    GridPosition(0.46f, 0.59f), // 7
    GridPosition(0.54f, 0.60f), // 8

    // --- MÁSODIK KÖR (9-20) ---
    GridPosition(0.63f, 0.57f), // 9
    GridPosition(0.67f, 0.49f), // 10
    GridPosition(0.66f, 0.39f), // 11
    GridPosition(0.59f, 0.31f), // 12
    GridPosition(0.49f, 0.28f), // 13
    GridPosition(0.39f, 0.31f), // 14
    GridPosition(0.31f, 0.38f), // 15
    GridPosition(0.29f, 0.48f), // 16
    GridPosition(0.31f, 0.59f), // 17
    GridPosition(0.39f, 0.67f), // 18
    GridPosition(0.50f, 0.70f), // 19
    GridPosition(0.61f, 0.68f), // 20

    // --- HARMADIK KÖR (21-32) ---
    GridPosition(0.72f, 0.61f), // 21
    GridPosition(0.76f, 0.50f), // 22
    GridPosition(0.74f, 0.38f), // 23
    GridPosition(0.67f, 0.26f), // 24
    GridPosition(0.56f, 0.19f), // 25
    GridPosition(0.44f, 0.17f), // 26
    GridPosition(0.31f, 0.21f), // 27
    GridPosition(0.21f, 0.30f), // 28
    GridPosition(0.16f, 0.42f), // 29
    GridPosition(0.16f, 0.55f), // 30
    GridPosition(0.22f, 0.68f), // 31
    GridPosition(0.33f, 0.78f), // 32

    // --- KÜLSŐ ÍV ÉS FAKANÁL (33-35) ---
    GridPosition(0.47f, 0.83f), // 33
    GridPosition(0.63f, 0.82f), // 34
    GridPosition(0.82f, 0.26f)  // 35 - Kiugrik a spirálból jobbra fel, a fakanál nyelére
)

@Composable
fun GameBoard(bubblesData: List<BubbleInfo>) {
    // Feltételezzük, hogy a bubbleGridMap elérhető itt

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 1. Háttérkép
        Image(
            painter = painterResource(id = R.drawable.ust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds // Vagy Fit, attól függően, hogy tartod meg az arányokat
        )

        // 2. A buborékok lehelyezése a relatív rács alapján
        bubblesData.forEachIndexed { index, data ->
            // Ha van a térképünkön ilyen indexű pozíció
            if (index < bubbleGridMap.size) {
                val gridPos = bubbleGridMap[index]

                // Kiszámoljuk a pontos DP-t a képernyő aktuális méretéből
                val offsetX = maxWidth * gridPos.xPercent
                val offsetY = maxHeight * gridPos.yPercent

                Box(
                    modifier = Modifier.offset(
                        x = offsetX - 20.dp, // -20dp a buborék (40dp) feléhez igazítás miatt
                        y = offsetY - 20.dp
                    )
                ) {
                    Bubble(
                        width = 40,
                        height = 40,
                        fontSize = 20,
                        score = data.score,
                        victoryPoint = data.victoryPoint,
                        hasRuby = data.hasRuby
                    )
                }
            }
        }
    }
}

// Segéd adatmodell
data class BubbleInfo(val score: Int, val victoryPoint: Int, val hasRuby: Boolean)

@Preview( widthDp = 1904, heightDp = 854)
@Composable
fun SpiralBoardPreview() {
    // 1. Generálunk néhány tesztadatot (0-tól 35-ig)
    val testBubbles = remember {
        List(36) { i ->
            BubbleInfo(
                score = i,
                victoryPoint = if (i % 5 == 0) i + 10 else 0, // Minden 5. kap pontot
                hasRuby = i % 7 == 0 // Minden 7. kap rubintot
            )
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.ust), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
        GameBoard(bubblesData = testBubbles)
    }
}
