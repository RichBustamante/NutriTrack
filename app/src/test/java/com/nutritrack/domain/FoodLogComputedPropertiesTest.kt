package com.nutritrack.domain

import com.nutritrack.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tests the computed nutrition properties on [FoodLog] to verify that
 * macros are correctly scaled by mass.
 */
class FoodLogComputedPropertiesTest {

    @Test
    fun `calories are correctly calculated from mass`() {
        // Apple: 52 kcal per 100g, eating 150g → 78 kcal
        val log = TestFixtures.appleLog(massGrams = 150.0)
        assertEquals(78.0, log.calories, 0.01)
    }

    @Test
    fun `protein is correctly scaled by mass`() {
        // Chicken: 31g protein per 100g, eating 200g → 62g
        val log = TestFixtures.chickenLog(massGrams = 200.0)
        assertEquals(62.0, log.protein, 0.01)
    }

    @Test
    fun `fat is correctly scaled by mass`() {
        val log = TestFixtures.chickenLog(massGrams = 100.0)
        assertEquals(3.6, log.fat, 0.01)
    }

    @Test
    fun `carbohydrates are correctly scaled by mass`() {
        val log = TestFixtures.appleLog(massGrams = 200.0)
        assertEquals(28.0, log.carbohydrates, 0.01)
    }

    @Test
    fun `fiber is correctly scaled by mass`() {
        val log = TestFixtures.appleLog(massGrams = 100.0)
        assertEquals(2.4, log.fiber, 0.01)
    }

    @Test
    fun `sodium is correctly scaled by mass`() {
        val log = TestFixtures.appleLog(massGrams = 1000.0)
        assertEquals(0.01, log.sodium, 0.0001)
    }

    @Test
    fun `zero mass results in zero for all macros`() {
        val log = TestFixtures.appleLog(massGrams = 0.0)
        assertEquals(0.0, log.calories, 0.001)
        assertEquals(0.0, log.protein, 0.001)
        assertEquals(0.0, log.fat, 0.001)
        assertEquals(0.0, log.carbohydrates, 0.001)
    }
}
