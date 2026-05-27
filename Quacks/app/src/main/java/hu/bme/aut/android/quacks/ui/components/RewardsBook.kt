package hu.bme.aut.android.quacks.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward

@Composable
fun RewardsBook(modifier: Modifier = Modifier, butterflyRewards: List<EvaluationReward> = emptyList(),
                spiderRewards: List<EvaluationReward> = emptyList(),
                ghostRewards: List<EvaluationReward> = emptyList(),
){

    Column(modifier = modifier) {

        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(),){
            Image(painter = painterResource(id= R.drawable.rewards_book), contentDescription = "a Button",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize())
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {

                Row(modifier = Modifier.fillMaxWidth(0.8f).fillMaxHeight(0.85f),
                    horizontalArrangement = Arrangement.Start)
                {
                    Column(modifier = Modifier.fillMaxWidth(0.5f).fillMaxHeight()) {
                        MedievalText(inputString = "Spider Rewards", fontSize = 40)
                        if (spiderRewards.isNotEmpty()){
                            LazyColumn(modifier= Modifier.fillMaxWidth().fillMaxHeight(0.5f)
                            ) {
                                items(spiderRewards.size) {
                                    Reward(modifier= Modifier.fillMaxHeight(0.2f), reward = spiderRewards[it])
                                }
                            }
                        }
                        else{
                            MedievalText("You got no rewards from  spider tokens", fontSize = 30)
                        }
                        MedievalText(inputString = "Butterfly Rewards", fontSize = 40)
                        if (butterflyRewards.isNotEmpty()){
                            LazyColumn(modifier= Modifier.fillMaxWidth().fillMaxHeight()
                            ) {
                                items(butterflyRewards.size) {
                                    Reward(modifier= Modifier.fillMaxHeight(0.2f), reward = butterflyRewards[it])
                                }
                            }
                        }
                        else{
                            MedievalText("You got no rewards from butterfly tokens", fontSize = 30, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                        }

                    }
                    Spacer(modifier = Modifier.fillMaxWidth(0.2f))
                    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        MedievalText(inputString = "Ghost Rewards", fontSize = 40)
                        if (butterflyRewards.isNotEmpty()){
                            LazyColumn(modifier= Modifier.fillMaxWidth().fillMaxHeight()
                            ) {
                                items(ghostRewards.size) {
                                    Reward(modifier= Modifier.fillMaxHeight(0.2f), reward = ghostRewards[it])
                                }
                            }
                        }

                        else{
                        MedievalText("You got no rewards from ghost tokens", fontSize = 30, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                        }
                    }
                }
            }

        }

    }
}

@Preview(
    name = "Landscape Mode",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape"
)
@Composable
fun RewardsBookPreview(){
    RewardsBook(modifier = Modifier.fillMaxWidth(), spiderRewards = listOf(EvaluationReward(1, R.drawable.rubint_nagy)))
}