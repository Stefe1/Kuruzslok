package hu.bme.aut.android.quacks

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import hu.bme.aut.android.quacks.ui.navigation.Nav
import hu.bme.aut.android.quacks.ui.theme.QuacksTheme

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        auth = Firebase.auth

        auth.signInAnonymously()
        requestedOrientation= ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        setContent {
            Nav()
        }
    }
}

@Composable
fun FirebaseTestScreen() {
    // Egy változó, ami a képernyőn lévő szöveget tárolja
    var statusText by remember { mutableStateOf("Kattints a gombra a teszthez!") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = statusText, modifier = Modifier.padding(bottom = 16.dp))

        Button(onClick = {
            statusText = "Küldés folyamatban..."

            // 4. Lépés: Csatlakozás az adatbázishoz
            val database = Firebase.database.reference

            // Írás egy "test_message" nevű mezőbe
            database.child("test_message").setValue("Hello Kuruzslók a Firebase-ből!")
                .addOnSuccessListener {
                    statusText = "Sikeres írás! Nézd meg a Firebase Console-t!"
                }
                .addOnFailureListener { error ->
                    statusText = "Hiba történt: ${error.message}"
                }
        }) {
            Text("Teszt üzenet küldése")
        }
    }
}