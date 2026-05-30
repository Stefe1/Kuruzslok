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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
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
fun RewardsBook(
    modifier: Modifier = Modifier,
    butterflyRewards: List<EvaluationReward> = emptyList(),
    spiderRewards: List<EvaluationReward> = emptyList(),
    ghostRewards: List<EvaluationReward> = emptyList(),
){
    Column(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight()){
            Image(
                painter = painterResource(id= R.drawable.rewards_book),
                contentDescription = "Rewards Book Background",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.80f)
                        .fillMaxHeight(0.85f)
                        .padding(top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {

                    // --- BAL OLDALI LAP ---
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(end = 24.dp)
                    ) {



                            // CSERE: LazyColumn helyett sima Column!


                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    MedievalText(inputString = "Spider Rewards", fontSize = 35) // Picit kisebb betűméret a címnek
                                    if (spiderRewards.isNotEmpty()) {
                                        // CSERE: A forEach végigmegy a listán görgetés nélkül
                                        spiderRewards.forEach { rewardItem ->
                                            // A fillMaxHeight(0.2f) helyett egy fix, kisebb magasságot adunk (vagy paddingot)
                                            Reward(
                                                modifier = Modifier.height(45.dp)
                                                    .padding(vertical = 4.dp),
                                                reward = rewardItem
                                            )
                                        }
                                    }
                                    else {
                                        MedievalText("You got no rewards from spider tokens", fontSize = 24)
                                    }
                                }
                            // CSERE: LazyColumn helyett sima Column!
                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                MedievalText(inputString = "Butterfly Rewards", fontSize = 35)
                                if (butterflyRewards.isNotEmpty()) {
                                    butterflyRewards.forEach { rewardItem ->
                                        Reward(
                                            modifier = Modifier.height(45.dp)
                                                .padding(vertical = 4.dp),
                                            reward = rewardItem
                                        )
                                    }
                                }
                                else {
                                MedievalText("You got no rewards from butterfly tokens", fontSize = 24, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                                }
                            }
                        }


                    Spacer(modifier = Modifier.weight(0.15f))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(start = 24.dp)
                    ) {
                        MedievalText(inputString = "Ghost Rewards", fontSize = 35)

                        if (ghostRewards.isNotEmpty()){
                            // CSERE: LazyColumn helyett sima Column!
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ghostRewards.forEach { rewardItem ->
                                    Reward(
                                        modifier = Modifier.height(45.dp).padding(vertical = 4.dp),
                                        reward = rewardItem
                                    )
                                }
                            }
                        } else {
                            MedievalText("You got no rewards from ghost tokens", fontSize = 24, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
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
    RewardsBook(
        modifier = Modifier.fillMaxWidth(),
        spiderRewards = listOf(EvaluationReward(1, R.drawable.rubint_nagy))
    )
}