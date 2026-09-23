package hu.bme.aut.android.quacks.ui.components

import android.R.attr.description
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.converters.ColourConverter
import hu.bme.aut.android.quacks.data.database.entity.PlayerData

@Composable
fun LobbyBoard(modifier: Modifier = Modifier, lobbyCode: String, players: List<PlayerData>){
    Row(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(),){
            Image(painter = painterResource(id=R.drawable.nevtablas_tabla), contentDescription = "a Button",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize())
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(0.2f).fillMaxHeight(0.25f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center)
                {
                    MedievalText(inputString = "Lobby Code: $lobbyCode", fontSize = 20)
                }
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f).padding(start = 70.dp, end = 20.dp,top = 20.dp))
                {
                    MedievalText(inputString = "Players:")
                    LazyColumn(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp,top = 20.dp)){
                        items(players){ player ->
                            MedievalText(inputString = "- ${player.name}", textAlign = TextAlign.Start, fontSize = 30, color = ColourConverter.convertStringToColour(player.colour))
                        }

                    }
                }
            }

        }
    }
}

@Preview
@Composable
fun LobbyBoardPreview(){
    LobbyBoard(lobbyCode = "abc", players = listOf(PlayerData("a"),PlayerData("b"),PlayerData("c"),PlayerData("d")))
}