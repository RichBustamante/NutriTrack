package com.nutritrack

import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.model.MealType
import java.time.LocalDate

/**
 * Central place for test fixtures so every test file uses the same
 * consistent data rather than duplicating literals.
 */
object TestFixtures {

    val apple = FoodItem(
        id = 1L,
        barcode = "1234567890",
        name = "Apple",
        brand = "Generic",
        caloriesPer100g = 52.0,
        proteinPer100g = 0.3,
        fatPer100g = 0.2,
        saturatedFatPer100g = 0.0,
        carbohydratesPer100g = 14.0,
        sugarsPer100g = 10.0,
        fiberPer100g = 2.4,
        sodiumPer100g = 0.001,
    )

    val chickenBreast = FoodItem(
        id = 2L,
        barcode = null,
        name = "Chicken Breast",
        brand = null,
        caloriesPer100g = 165.0,
        proteinPer100g = 31.0,
        fatPer100g = 3.6,
        saturatedFatPer100g = 1.0,
        carbohydratesPer100g = 0.0,
        sugarsPer100g = 0.0,
        fiberPer100g = 0.0,
        sodiumPer100g = 0.074,
    )

    val today: LocalDate = LocalDate.of(2025, 6, 15)

    fun appleLog(massGrams: Double = 150.0) = FoodLog(
        id = 1L,
        foodItem = apple,
        massGrams = massGrams,
        dateEpochDay = today.toEpochDay(),
        mealType = MealType.BREAKFAST,
    )

    fun chickenLog(massGrams: Double = 200.0) = FoodLog(
        id = 2L,
        foodItem = chickenBreast,
        massGrams = massGrams,
        dateEpochDay = today.toEpochDay(),
        mealType = MealType.LUNCH,
    )
}
