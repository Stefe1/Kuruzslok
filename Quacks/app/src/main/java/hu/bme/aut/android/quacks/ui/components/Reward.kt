package hu.bme.aut.android.quacks.ui.components

import android.widget.Space
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.quacks.R
import hu.bme.aut.android.quacks.data.gamemodel.phases.rewards.EvaluationReward

@Composable
fun Reward(modifier: Modifier = Modifier, reward: EvaluationReward){


    Row(modifier=modifier, verticalAlignment = Alignment.CenterVertically) {
        MedievalText(inputString = "- ${reward.count.toString()}x", fontSize = 50)
        Spacer(modifier= Modifier.fillMaxWidth(0.3f))
        Box(contentAlignment = Alignment.BottomEnd){

            if(reward.ingredientValue>0){
                IngredientIcon(modifier= Modifier.fillMaxHeight().fillMaxWidth(0.2f), fontSize = 30,iconId = reward.iconId, value = reward.ingredientValue)
            }
            else{
                Image(painter = painterResource(id=reward.iconId), contentDescription = "a Button",)
            }
        }
    }

}
@Preview
@Composable
fun RewardPreview(){
    Reward( modifier = Modifier.fillMaxWidth().height(100.dp), EvaluationReward(1, R.drawable.ingredient_mushroom, ingredientValue = 2))
}