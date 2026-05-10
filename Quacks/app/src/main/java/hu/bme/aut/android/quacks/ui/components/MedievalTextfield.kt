package hu.bme.aut.android.quacks.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.bme.aut.android.quacks.R

@Composable
fun MedievalTextField(modifier: Modifier = Modifier,
                  fontSize: Int = 50,
                  inputString: String,
                    placeholder: String,
                      onValueChange: (String) -> Unit
){


    Box(contentAlignment = Alignment.Center, modifier=modifier)
    {
        Image(modifier = Modifier.fillMaxSize(),painter = painterResource(id=R.drawable.tabla), contentDescription = "Medieval Button", contentScale = ContentScale.FillBounds,)
        TextField(
            value = inputString,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                fontFamily = FontFamily(Font(resId = R.font.jacquard, weight = FontWeight.Normal)),
                color = Color.White,
                fontSize = fontSize.sp,
            ),
            // Hogy átlátszó legyen, és látszódjon a tábla!
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ), placeholder = {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    MedievalText(
                        inputString = placeholder,
                        color = Color.White,
                        fontSize = fontSize
                    )
                }
            }
        )// 2. JAVÍTÁS: Ez a zárójel hiányzott!
    }

}

@Preview
@Composable
fun MedievalTextFieldPreview(){
    MedievalTextField(inputString = "", placeholder = "Username", modifier = Modifier.height(200.dp), onValueChange = {})
}