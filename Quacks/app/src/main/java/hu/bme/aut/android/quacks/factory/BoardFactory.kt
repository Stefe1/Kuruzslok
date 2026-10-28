package hu.bme.aut.android.quacks.factory

import hu.bme.aut.android.quacks.converters.IngredientConverter
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.Field

object BoardFactory {
    fun generateEmptyBoard(): List<Field> {
        val victoryPointIncreases = intArrayOf(6, 10, 14, 18, 22, 26, 29, 32, 35, 38, 41, 44, 48, 51, 53)
        val rubies = setOf(5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52)

        var currentBuyingPower = 0
        var currentVictoryPoint = 0

        return List(54) { i ->
            if (currentVictoryPoint < victoryPointIncreases.size && i == victoryPointIncreases[currentVictoryPoint]) {
                currentVictoryPoint++
            }


            if ((i > 0 && i < 15) || i % 2 == 1) {
                currentBuyingPower += if (i == 53) 2 else 1
            }


            Field(
                ingredient = null, // Alapból üres minden mező
                hasRuby = rubies.contains(i),

                score = currentBuyingPower,
                victoryPoint = currentVictoryPoint
            )
        }
    }

    fun generateBoardFromUsedCauldron(usedCauldron: List<FieldEntity>): List<Field>{
        val board = generateEmptyBoard().toMutableList()
        usedCauldron.forEach { fieldEntity ->
            val field = board[fieldEntity.fieldNumber]
            board[fieldEntity.fieldNumber] = field.copy(ingredient = IngredientConverter.createIngredient(fieldEntity.ingredient.type, fieldEntity.ingredient.value))
        }
        return board
    }

}