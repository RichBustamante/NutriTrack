package com.nutritrack.data.local.entity

import com.nutritrack.data.local.dao.FoodLogWithItem
import com.nutritrack.data.remote.dto.ProductDto
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.model.MealType

fun FoodItemEntity.toDomain() = FoodItem(
    id = id,
    barcode = barcode,
    name = name,
    brand = brand,
    caloriesPer100g = caloriesPer100g,
    proteinPer100g = proteinPer100g,
    fatPer100g = fatPer100g,
    saturatedFatPer100g = saturatedFatPer100g,
    carbohydratesPer100g = carbohydratesPer100g,
    sugarsPer100g = sugarsPer100g,
    fiberPer100g = fiberPer100g,
    sodiumPer100g = sodiumPer100g,
)

fun FoodItem.toEntity() = FoodItemEntity(
    id = id,
    barcode = barcode,
    name = name,
    brand = brand,
    caloriesPer100g = caloriesPer100g,
    proteinPer100g = proteinPer100g,
    fatPer100g = fatPer100g,
    saturatedFatPer100g = saturatedFatPer100g,
    carbohydratesPer100g = carbohydratesPer100g,
    sugarsPer100g = sugarsPer100g,
    fiberPer100g = fiberPer100g,
    sodiumPer100g = sodiumPer100g,
)

fun ProductDto.toDomain() = FoodItem(
    barcode = barcode,
    name = name ?: "Unknown",
    brand = brand,
    caloriesPer100g = nutriments?.caloriesPer100g ?: 0.0,
    proteinPer100g = nutriments?.proteinPer100g ?: 0.0,
    fatPer100g = nutriments?.fatPer100g ?: 0.0,
    saturatedFatPer100g = nutriments?.saturatedFatPer100g ?: 0.0,
    carbohydratesPer100g = nutriments?.carbohydratesPer100g ?: 0.0,
    sugarsPer100g = nutriments?.sugarsPer100g ?: 0.0,
    fiberPer100g = nutriments?.fiberPer100g ?: 0.0,
    sodiumPer100g = nutriments?.sodiumPer100g ?: 0.0,
)

fun FoodLogWithItem.toDomain() = FoodLog(
    id = id,
    foodItem = FoodItem(
        id = fi_id,
        barcode = barcode,
        name = name,
        brand = brand,
        caloriesPer100g = caloriesPer100g,
        proteinPer100g = proteinPer100g,
        fatPer100g = fatPer100g,
        saturatedFatPer100g = saturatedFatPer100g,
        carbohydratesPer100g = carbohydratesPer100g,
        sugarsPer100g = sugarsPer100g,
        fiberPer100g = fiberPer100g,
        sodiumPer100g = sodiumPer100g,
    ),
    massGrams = massGrams,
    dateEpochDay = dateEpochDay,
    mealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.UNSPECIFIED),
    loggedAtMs = loggedAtMs,
)
