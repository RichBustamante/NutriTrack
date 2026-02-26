package com.nutritrack.domain.model

data class FoodItem(
    val id: Long = 0,
    val barcode: String? = null,
    val name: String,
    val brand: String? = null,
    // Nutrition per 100g
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val saturatedFatPer100g: Double = 0.0,
    val carbohydratesPer100g: Double,
    val sugarsPer100g: Double = 0.0,
    val fiberPer100g: Double = 0.0,
    val sodiumPer100g: Double = 0.0,
)

data class FoodLog(
    val id: Long = 0,
    val foodItem: FoodItem,
    val massGrams: Double,
    val dateEpochDay: Long, // LocalDate.toEpochDay()
    val mealType: MealType = MealType.UNSPECIFIED,
    val loggedAtMs: Long = System.currentTimeMillis(),
) {
    val calories: Double get() = foodItem.caloriesPer100g * massGrams / 100.0
    val protein: Double get() = foodItem.proteinPer100g * massGrams / 100.0
    val fat: Double get() = foodItem.fatPer100g * massGrams / 100.0
    val saturatedFat: Double get() = foodItem.saturatedFatPer100g * massGrams / 100.0
    val carbohydrates: Double get() = foodItem.carbohydratesPer100g * massGrams / 100.0
    val sugars: Double get() = foodItem.sugarsPer100g * massGrams / 100.0
    val fiber: Double get() = foodItem.fiberPer100g * massGrams / 100.0
    val sodium: Double get() = foodItem.sodiumPer100g * massGrams / 100.0
}

enum class MealType {
    UNSPECIFIED, BREAKFAST, LUNCH, DINNER, SNACK
}

data class DayNutrition(
    val dateEpochDay: Long,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0,
    val saturatedFat: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val sugars: Double = 0.0,
    val fiber: Double = 0.0,
    val sodium: Double = 0.0,
    val logCount: Int = 0,
)
