package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.display.RatDirection

@Composable
fun DisplayRats(modifier: Modifier, direction: RatDirection){


    Box(modifier = modifier,
        contentAlignment = Alignment.TopCenter)
    {
        when(direction){
            RatDirection.LEFT -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.rat_tail_left), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
            }
            RatDirection.RIGHT -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.rat_tail_right), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
            }
            RatDirection.UP -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.rat_tail_up), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
            }
            RatDirection.DOWN -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.rat_tail_down), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
            }
        }
    }

}
@Preview
@Composable
fun DisplayRatsPreview(){
    DisplayRats(modifier = Modifier.width(100.dp).height(100.dp), direction = RatDirection.DOWN)
}