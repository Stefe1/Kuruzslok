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
import hu.bme.aut.android.quacks.data.Field
import hu.bme.aut.android.quacks.factory.IconFactory
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameBoard(modifier: Modifier = Modifier, bubblesData: List<Field>, startingPosition: Int = 0, ratBonus: Int = 0) {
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
                if (data.ingredient==null){
                    if (bubblesData.indexOf(data)==startingPosition){
                        StartingFieldIcon(modifier = Modifier.width(28.dp).height(28.dp))
                    }
                    else if(bubblesData.indexOf(data)==startingPosition+ ratBonus&&ratBonus!=0){
                        RatBonusFieldIcon(modifier = Modifier.width(28.dp).height(28.dp))
                    }
                    else{
                        Bubble(
                            width = 28,
                            height = 28,
                            fontSize = 20, // Kicsit kisebb betű, hogy elférjen
                            score = data.score,
                            victoryPoint = data.victoryPoint,
                            hasRuby = data.hasRuby
                        )
                    }
                }
                else{
                    IngredientIcon(value = data.ingredient!!.value,
                        modifier = Modifier.width(28.dp).height(28.dp),
                        fontSize = 20, // Kicsit kisebb betű, hogy elférjen
                        iconId = IconFactory.buildIconId(data.ingredient!!)
                        )
                }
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
    val victoryPointIncreases = intArrayOf(6, 10, 14, 18, 22, 26, 29, 32, 35, 38, 41, 44, 48, 51, 53)
    // List helyett Set a villámgyors keresésért
    val rubies = setOf(5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52)

    var currentBuyingPower = 0 // A Java kódban ez volt a "value"
    var currentVictoryPoint = 0 // A Java kódban ez volt a "victoryPoint"

    // 1. Generálunk néhány tesztadatot (0-tól 35-ig)
    val testBubbles = remember {
        List(54) { i ->
            // 1. Győzelmi pont növelése, ha elértük a határértéket
            if (currentVictoryPoint < victoryPointIncreases.size && i == victoryPointIncreases[currentVictoryPoint]) {
                currentVictoryPoint++
            }

            // 2. Vásárlóerő növelése a megadott logika alapján
            if ((i > 0 && i < 15) || i % 2 == 1) {
                currentBuyingPower += if (i == 53) 2 else 1
            }

            // 3. Mező létrehozása
            Field(
                ingredient = null, // Alapból üres minden mező
                hasRuby = rubies.contains(i),

                // Kérlek, ellenőrizd, hogy a Kotlin data class-odban melyik paraméter mit jelent!
                // Itt a "score"-nak adom a győzelmi pontot (VP), és a "victoryPoint"-nak a vásárlóerőt.
                score = currentBuyingPower,
                victoryPoint = currentVictoryPoint
            )
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        GameBoard(modifier = Modifier.width(500.dp).height(400.dp),bubblesData = testBubbles, ratBonus = 1)
    }
}
