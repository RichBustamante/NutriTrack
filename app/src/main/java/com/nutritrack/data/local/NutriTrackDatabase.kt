package com.nutritrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nutritrack.data.local.dao.FoodItemDao
import com.nutritrack.data.local.dao.FoodLogDao
import com.nutritrack.data.local.entity.FoodItemEntity
import com.nutritrack.data.local.entity.FoodLogEntity

@Database(
    entities = [FoodItemEntity::class, FoodLogEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun foodItemDao(): FoodItemDao
    abstract fun foodLogDao(): FoodLogDao
}
