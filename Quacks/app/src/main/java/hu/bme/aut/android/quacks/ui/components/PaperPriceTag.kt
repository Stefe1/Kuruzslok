package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.rubieshop.Enum.PriceTagContent

@Composable
fun PaperPriceTag(modifier: Modifier = Modifier, content: PriceTagContent) {
    Box(modifier = modifier,
        contentAlignment = Alignment.TopCenter)
    {
        when(content){
            PriceTagContent.RUBIE_FOR_FLASK -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.price_tag_left), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
                Box(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight(),
                    contentAlignment = Alignment.Center)
                {
                    Image(modifier = Modifier.fillMaxSize(0.75f),painter = painterResource(id= R.drawable.flask_for_rubies), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)

                }
            }
            PriceTagContent.RUBIE_FOR_STARTING -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.price_tag_right), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
                Box(modifier = Modifier.fillMaxWidth(0.75f).fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart)
                {
                    Image(modifier = Modifier.fillMaxSize(0.75f),painter = painterResource(id=R.drawable.starting_point_for_rubies), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)

                }
            }
            PriceTagContent.SCORE_FOR_VICTORY_POINTS -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.price_tag_left), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
                Box(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight(),
                    contentAlignment = Alignment.Center)
                {
                    Image(modifier = Modifier.fillMaxSize(0.75f),painter = painterResource(id= R.drawable.victory_points_for_score), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)

                }
            }
            PriceTagContent.RUBIE_FOR_VICTORY_POINTS -> {
                Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.price_tag_right), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
                Box(modifier = Modifier.fillMaxWidth(0.75f).fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart)
                {
                    Image(modifier = Modifier.fillMaxSize(0.75f),painter = painterResource(id=R.drawable.victory_points_for_rubies), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)

                }
            }
        }
    }
}

@Preview
@Composable
fun PaperPriceTagPreview(){
    PaperPriceTag( modifier = Modifier
        .width(200.dp)
        .height(100.dp),PriceTagContent.SCORE_FOR_VICTORY_POINTS)
}