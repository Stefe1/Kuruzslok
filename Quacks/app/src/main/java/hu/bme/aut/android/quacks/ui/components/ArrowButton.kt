package hu.bme.aut.android.quacks.ui.components

import android.R.attr.onClick
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
fun ArrowButton(width: Int = 100, height: Int = 100,left: Boolean=true, onClick: () -> Unit = {}){


    Box(modifier = Modifier.width(width.dp).height(height.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center)
    {
        Image(modifier = Modifier.fillMaxSize(),painter =  if (left) painterResource(id=R.drawable.arrow_left) else painterResource(id=R.drawable.arrow_right), contentDescription = "Medieval Button", contentScale = ContentScale.FillBounds,)

    }

}

@Composable
fun ArrowButton(modifier: Modifier,left: Boolean=true, onClick: () -> Unit = {}){


    Box(modifier = modifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center)
    {
        Image(modifier = Modifier.fillMaxSize(),painter =  if (left) painterResource(id=R.drawable.arrow_left) else painterResource(id=R.drawable.arrow_right), contentDescription = "Medieval Button", contentScale = ContentScale.FillBounds,)

    }

}

@Preview
@Composable
fun ArrowButtonPreview(){
    ArrowButton(left = false)
}