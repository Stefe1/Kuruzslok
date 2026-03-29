package hu.bme.aut.android.quacks.ui.components

import androidx.annotation.Size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import hu.bme.aut.android.quacks.R

@Composable
fun MedievalText(inputString: String="", color: Color= Color.White, fontSize: Int=50,textAlign: TextAlign= TextAlign.Center){
    Text(text = inputString,
        fontFamily =  FontFamily(Font(R.font.jacquard, FontWeight.Normal)),
        color = color,
        fontSize = fontSize.sp,
        textAlign = textAlign,
    )
}