package hu.bme.aut.android.quacks.ui.components

import android.R.attr.onClick
import android.R.attr.text
import android.util.Log.e
import android.widget.Button
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
fun MedievalButton(
    modifier: Modifier = Modifier,
    fontSize: Int = 50,
    inputString: String = "",
    isEnabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    val buttonAlpha = if (isEnabled) 1f else 0.6f

    MedievalBoard(
        modifier = modifier.alpha(buttonAlpha), // Csak az alphát hagyjuk itt!
        fontSize = fontSize,
        inputString = inputString,
        isEnabled = isEnabled,  // Továbbadjuk
        onClick = onClick       // Továbbadjuk a valódi navigációt!
    )
}

@Preview
@Composable
fun MedievalButtonPreview(){
    MedievalButton(inputString = "E", modifier = Modifier.height(200.dp))
}

