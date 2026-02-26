package com.nutritrack.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenFoodFactsProductResponse(
    @Json(name = "status") val status: Int = 0,
    @Json(name = "product") val product: ProductDto? = null,
)

@JsonClass(generateAdapter = true)
data class OpenFoodFactsSearchResponse(
    @Json(name = "count") val count: Int = 0,
    @Json(name = "products") val products: List<ProductDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ProductDto(
    @Json(name = "code") val barcode: String? = null,
    @Json(name = "product_name") val name: String? = null,
    @Json(name = "brands") val brand: String? = null,
    @Json(name = "nutriments") val nutriments: NutrimentsDto? = null,
)

@JsonClass(generateAdapter = true)
data class NutrimentsDto(
    @Json(name = "energy-kcal_100g") val caloriesPer100g: Double? = null,
    @Json(name = "proteins_100g") val proteinPer100g: Double? = null,
    @Json(name = "fat_100g") val fatPer100g: Double? = null,
    @Json(name = "saturated-fat_100g") val saturatedFatPer100g: Double? = null,
    @Json(name = "carbohydrates_100g") val carbohydratesPer100g: Double? = null,
    @Json(name = "sugars_100g") val sugarsPer100g: Double? = null,
    @Json(name = "fiber_100g") val fiberPer100g: Double? = null,
    @Json(name = "sodium_100g") val sodiumPer100g: Double? = null,
)
