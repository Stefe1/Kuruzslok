package hu.bme.aut.android.quacks.factory

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.ingredients.MushroomSet1Rule
import hu.bme.aut.android.quacks.data.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.ingredients.Skull
import hu.bme.aut.android.quacks.data.ingredients.WhiteChip
import kotlin.reflect.KClass

object RuleFactory {
    fun buildRules(config: GameConfig): Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> {
        val rules = mutableMapOf<KClass<out Ingredient>, IngredientRule<out Ingredient>>()
        
        rules[Mushroom::class] = when (config.mushroomSet) {
            "SET_1" -> MushroomSet1Rule()
            else -> MushroomSet1Rule()
        }
        // Itt jön a többi (Skull, Spider, stb.)
        return rules
    }

    fun createIngredient(type: String, value: Int): Ingredient {
        return when (type) {
            "White" -> WhiteChip(value)
            "Pumpkin" -> Pumpkin(value)
            "Mushroom" -> Mushroom(value)
            "Skull" -> Skull(value)
            else -> WhiteChip(1)
        }
    }
}