package hu.bme.aut.android.quacks.ui.components

import android.R.attr.maxHeight
import android.R.attr.maxWidth
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameBoard(modifier: Modifier = Modifier, bubblesData: List<BubbleInfo>) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.cauldron_empty),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds // Vagy Fit, attól függően, hogy tartod meg az arányokat
        )

        // 1. KORREKCIÓ: Az üst közepe kicsit feljebb és balrább van a képen
        val centerX = maxWidth / 2.05f
        val centerY = maxHeight / 2.3f // Feljebb toljuk a spirál közepét

        // 2. KORREKCIÓ: Sűrűbb spirál kell
        val chordLength = 32.0  // Kisebb távolság egymás után (szorosabb lánc)
        val coilSpacing = 25.0f   // Kisebb távolság a körök között (nem lóg ki)
        val stretchX = 1.9f     // Erősebb vízszintes elnyújtás az ellipszis miatt

        // 3. KORREKCIÓ: Kezdő szög és sugár
        // Ha növeled a kezdő szöget, a közepén nagyobb lesz a "lyuk"
        var currentAngle = 4.5

        bubblesData.forEach { data ->
            val radius = (currentAngle * coilSpacing / (2 * Math.PI))

            // Itt a sin/cos váltással vagy negatív előjellel tudod forgatni az egészet,
            // ha nem jó irányba tekeredik.
            val xOffset = (cos(currentAngle) * radius * stretchX).dp
            val yOffset = (sin(currentAngle) * radius).dp

            Box(
                modifier = Modifier.offset(
                    x = centerX + xOffset - 14.dp, // A buborék méretének fele (40/2)
                    y = centerY + yOffset - 14.dp
                )
            ) {
                Bubble(
                    width = 28,
                    height = 28,
                    fontSize = 20, // Kicsit kisebb betű, hogy elférjen
                    score = data.score,
                    victoryPoint = data.score,
                    hasRuby = data.hasRuby
                )
            }
            currentAngle += chordLength / radius
        }
    }
}

// Segéd adatmodell
data class BubbleInfo(val score: Int, val victoryPoint: Int, val hasRuby: Boolean)

@Preview( widthDp = 1000, heightDp = 600)
@Composable
fun SpiralBoardPreview() {
    // 1. Generálunk néhány tesztadatot (0-tól 35-ig)
    val testBubbles = remember {
        List(55) { i ->
            BubbleInfo(
                score = i,
                victoryPoint = if (i % 5 == 0) i + 10 else 0, // Minden 5. kap pontot
                hasRuby = i % 7 == 0 // Minden 7. kap rubintot
            )
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        GameBoard(modifier = Modifier.width(500.dp).height(400.dp),bubblesData = testBubbles)
    }
}
