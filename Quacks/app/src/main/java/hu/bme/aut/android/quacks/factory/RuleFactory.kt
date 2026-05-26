package hu.bme.aut.android.quacks.factory

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.ingredients.Ghost
import hu.bme.aut.android.quacks.data.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.ingredients.MandrakeRuleSet1
import hu.bme.aut.android.quacks.data.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.ingredients.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.ingredients.Skull
import hu.bme.aut.android.quacks.data.ingredients.SkullSet1Rule
import hu.bme.aut.android.quacks.data.ingredients.Spider
import hu.bme.aut.android.quacks.data.ingredients.White
import hu.bme.aut.android.quacks.data.ingredients.WhiteSet1Rule
import kotlin.reflect.KClass

object RuleFactory {
    fun buildRules(config: GameConfig): Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> {
        val rules = mutableMapOf<KClass<out Ingredient>, IngredientRule<out Ingredient>>()
        
        rules[Mushroom::class] = when (config.mushroomSet) {
            "SET_1" -> MushroomRuleSet1()
            else -> MushroomRuleSet1()
        }
        rules[Pumpkin::class] = when (config.pumpkinSet) {
            "SET_1" -> PumpkinSet1Rule()
            else -> PumpkinSet1Rule()
        }
        rules[Mandrake::class] = when (config.mandrakeSet) {
            "SET_1" -> MandrakeRuleSet1()
            else -> MandrakeRuleSet1()
        }
        rules[White::class] = when (config.whiteSet) {
            "SET_1" -> WhiteSet1Rule()
            else -> WhiteSet1Rule()
        }
        rules[Skull::class] = when (config.skullSet) {
            "SET_1" -> SkullSet1Rule()
            else -> SkullSet1Rule()
        }
        // Itt jön a többi (Skull, Spider, stb.)
        return rules
    }

    fun createIngredient(type: String, value: Int): Ingredient {
        return when (type) {
            "White" -> White(value)
            "Pumpkin" -> Pumpkin(value)
            "Mushroom" -> Mushroom(value)
            "Skull" -> Skull(value)
            "Spider" -> Spider(value)
            "Butterfly" -> Butterfly(value)
            "Ghost" -> Ghost(value)
            "Mandrake" -> Mandrake(value)

            else -> White(1)
        }
    }
}