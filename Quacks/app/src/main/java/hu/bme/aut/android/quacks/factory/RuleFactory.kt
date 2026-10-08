package hu.bme.aut.android.quacks.factory

import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Butterfly
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ButterflyRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ghost
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.GhostRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Ingredient
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.IngredientRule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mandrake
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MandrakeRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Mushroom
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.MushroomRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Pumpkin
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.PumpkinSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Skull
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SkullSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.Spider
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset1.SpiderRuleSet1
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.White
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.WhiteSet1Rule
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.GhostRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.MandrakeRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SkullRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset2.SpiderRuleSet2
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.GhostRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MandrakeRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.MushroomRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.SkullRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset3.SpiderRuleSet3
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MandrakeRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.MushroomRuleSet4
import hu.bme.aut.android.quacks.data.gamemodel.ingredients.ruleset4.SkullRuleSet4
import kotlin.reflect.KClass

object RuleFactory {
    fun buildRules(config: GameConfig): Map<KClass<out Ingredient>, IngredientRule<out Ingredient>> {
        val rules = mutableMapOf<KClass<out Ingredient>, IngredientRule<out Ingredient>>()
        
        rules[Mushroom::class] = when (config.mushroomSet) {
            "SET_1" -> MushroomRuleSet1()
            "SET_3" -> MushroomRuleSet3()
            "SET_4" -> MushroomRuleSet4()
            else -> MushroomRuleSet1()
        }
        rules[Pumpkin::class] = when (config.pumpkinSet) {
            "SET_1" -> PumpkinSet1Rule()
            else -> PumpkinSet1Rule()
        }
        rules[Mandrake::class] = when (config.mandrakeSet) {
            "SET_1" -> MandrakeRuleSet1()
            "SET_2" -> MandrakeRuleSet2()
            "SET_3" -> MandrakeRuleSet3()
            "SET_4" -> MandrakeRuleSet4()
            else -> MandrakeRuleSet1()
        }
        rules[White::class] = when (config.whiteSet) {
            "SET_1" -> WhiteSet1Rule()
            else -> WhiteSet1Rule()
        }
        rules[Skull::class] = when (config.skullSet) {
            "SET_1" -> SkullSet1Rule()
            "SET_2" -> SkullRuleSet2()
            "SET_3" -> SkullRuleSet3()
            "SET_4" -> SkullRuleSet4()
            else -> SkullSet1Rule()
        }
        rules[Spider::class] = when (config.spiderSet) {
            "SET_1" -> SpiderRuleSet1()
            "SET_2" -> SpiderRuleSet2()
            "SET_3" -> SpiderRuleSet3()
            else -> SpiderRuleSet1()
        }
        rules[Ghost::class] = when (config.ghostSet) {
            "SET_1" -> GhostRuleSet1()
            "SET_2" -> GhostRuleSet2()
            "SET_3" -> GhostRuleSet3()
            else -> GhostRuleSet1()
        }
        rules[Butterfly::class] = when (config.butterflySet) {
            "SET_1" -> ButterflyRuleSet1()
            else -> ButterflyRuleSet1()
        }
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