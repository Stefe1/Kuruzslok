package hu.bme.aut.android.quacks.ui.components

import android.R.attr.onClick
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.bme.aut.android.quacks.R

@Composable
fun Bubble(width: Int = 1000, height: Int = 100, fontSize: Int = 50, score: Int, victoryPoint: Int =0, hasRuby: Boolean=false){


    Box(modifier = Modifier.width(width.dp).height(height.dp),
        contentAlignment = Alignment.TopCenter)
    {
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.buborek_nagy), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
        Box(modifier = Modifier.width(width.dp).height(height.dp),
            contentAlignment = Alignment.TopCenter)
        {
            Text(text = "$score",
                fontFamily =  FontFamily(Font(R.font.jacquard, FontWeight.Normal)),
                color = Color.Green,
                fontSize = fontSize.sp,
            )

        }
        if(victoryPoint!=0){
            Box(modifier = Modifier.width(width.dp).height(height.dp),
                contentAlignment = Alignment.BottomStart)
            {
                Box(modifier = Modifier.width((width/3).dp).height((height/3).dp), contentAlignment = Alignment.Center){
                    Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.buborek_tabla_nagy), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
                    Text(text = "$victoryPoint",
                        fontFamily =  FontFamily(Font(R.font.jacquard, FontWeight.Normal)),
                        color = Color.Yellow,
                        fontSize = (fontSize/2).sp,
                    )
                }

            }
        }
        if(hasRuby){
            Box(modifier = Modifier.width(width.dp).height(height.dp),
                contentAlignment = Alignment.CenterEnd)
            {
                Image(modifier = Modifier.width((width/3).dp).height((height/3).dp),painter = painterResource(id=R.drawable.rubint_nagy), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
            }
        }
    }

}
@Preview
@Composable
fun BubblePreview(){
    Bubble(score = 1,victoryPoint = 36, height = 100, width = 100, hasRuby = true)
}