package com.nutritrack.data

import com.nutritrack.TestFixtures
import com.nutritrack.data.local.entity.toDomain
import com.nutritrack.data.local.entity.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapperTest {

    @Test
    fun `FoodItem toEntity preserves all fields`() {
        val food = TestFixtures.apple
        val entity = food.toEntity()

        assertEquals(food.id, entity.id)
        assertEquals(food.barcode, entity.barcode)
        assertEquals(food.name, entity.name)
        assertEquals(food.brand, entity.brand)
        assertEquals(food.caloriesPer100g, entity.caloriesPer100g, 0.001)
        assertEquals(food.proteinPer100g, entity.proteinPer100g, 0.001)
        assertEquals(food.fatPer100g, entity.fatPer100g, 0.001)
        assertEquals(food.carbohydratesPer100g, entity.carbohydratesPer100g, 0.001)
        assertEquals(food.fiberPer100g, entity.fiberPer100g, 0.001)
        assertEquals(food.sodiumPer100g, entity.sodiumPer100g, 0.001)
    }

    @Test
    fun `FoodItemEntity toDomain preserves all fields`() {
        val food = TestFixtures.apple
        val entity = food.toEntity()
        val restored = entity.toDomain()

        assertEquals(food, restored)
    }

    @Test
    fun `round-trip FoodItem toEntity and back preserves data`() {
        val original = TestFixtures.chickenBreast
        val roundTripped = original.toEntity().toDomain()
        assertEquals(original, roundTripped)
    }

    @Test
    fun `FoodItem with null brand and barcode round-trips correctly`() {
        val noBarcode = TestFixtures.chickenBreast // brand = null, barcode = null
        val roundTripped = noBarcode.toEntity().toDomain()

        assertNull(roundTripped.brand)
        assertNull(roundTripped.barcode)
    }
}
