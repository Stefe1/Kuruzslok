package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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

@Composable
fun RatBonusFieldIcon(modifier: Modifier = Modifier){


    Box(modifier = modifier,
        contentAlignment = Alignment.TopCenter)
    {
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id= R.drawable.board_rat), contentDescription = "a Button", contentScale = ContentScale.FillBounds,)
    }

}

@Preview
@Composable
fun RatBonusFieldIconPreview(){
    RatBonusFieldIcon(modifier = Modifier.width(100.dp).height(100.dp))
}