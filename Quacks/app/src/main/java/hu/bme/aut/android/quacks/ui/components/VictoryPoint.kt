package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation.weight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.TableInfo
import hu.bme.aut.android.quacks.R

@Composable
fun VictoryPoint(modifier: Modifier = Modifier, victoryPoint: Int, fontSize: Int, players: List<Color>){
    Box(modifier = modifier, contentAlignment = Alignment.Center){
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.buborek_tabla_nagy), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
        Text(text = "$victoryPoint",
            fontFamily =  FontFamily(Font(R.font.jacquard, FontWeight.Normal)),
            color = Color.White,
            fontSize = (fontSize/2).sp,
        )

        Column(modifier = Modifier.fillMaxSize()){
            val rows = players.chunked(2)
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.Top) {
                    row.forEach { color ->
                        Box(modifier = Modifier.weight(1f).fillMaxSize(),
                            contentAlignment = Alignment.Center){
                                Box(modifier = Modifier.size(8.dp).background(color, shape = CircleShape)){
                                }
                            }
                    }
                    if (row.size==1){
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun VictoryPointPreview(){
    VictoryPoint(Modifier.width((100/3).dp).height((100/3).dp), victoryPoint = 36, fontSize = 50,
        listOf(Color.Blue, Color.Yellow))
}