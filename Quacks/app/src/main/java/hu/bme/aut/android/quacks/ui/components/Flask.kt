package hu.bme.aut.android.quacks.ui.components

import android.R.attr.left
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
fun Flask(width: Int = 100, height: Int = 200,active: Boolean=true, onClick: () -> Unit = {}){
    Box(modifier = Modifier.width(width.dp).height(height.dp).clickable(onClick = if (active) onClick else ({})),
        contentAlignment = Alignment.Center)
    {
        Image(modifier = Modifier.fillMaxSize(),painter =  if (active) painterResource(id=R.drawable.lombik_tele_zold) else painterResource(id=R.drawable.lombik_ures), contentDescription = "Medieval Button", contentScale = ContentScale.FillBounds,)

    }
}

@Preview
@Composable
fun FlaskPreview(){
    Flask(active = false)
}