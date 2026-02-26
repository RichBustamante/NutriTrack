package com.nutritrack.di

import android.content.Context
import androidx.room.Room
import com.nutritrack.BuildConfig
import com.nutritrack.data.local.NutriTrackDatabase
import com.nutritrack.data.local.dao.FoodItemDao
import com.nutritrack.data.local.dao.FoodLogDao
import com.nutritrack.data.remote.api.OpenFoodFactsService
import com.nutritrack.data.repository.FoodLogRepositoryImpl
import com.nutritrack.data.repository.FoodRepositoryImpl
import com.nutritrack.domain.repository.FoodLogRepository
import com.nutritrack.domain.repository.FoodRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NutriTrackDatabase =
        Room.databaseBuilder(context, NutriTrackDatabase::class.java, "nutritrack.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideFoodItemDao(db: NutriTrackDatabase): FoodItemDao = db.foodItemDao()

    @Provides
    fun provideFoodLogDao(db: NutriTrackDatabase): FoodLogDao = db.foodLogDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                        else HttpLoggingInterceptor.Level.NONE
            }
        )
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "NutriTrack/1.0 (Android)")
                .build()
            chain.proceed(request)
        }
        .build()

    @Provides
    @Singleton
    fun provideOpenFoodFactsService(okHttpClient: OkHttpClient, moshi: Moshi): OpenFoodFactsService =
        Retrofit.Builder()
            .baseUrl(BuildConfig.OPEN_FOOD_FACTS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenFoodFactsService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFoodRepository(impl: FoodRepositoryImpl): FoodRepository

    @Binds
    @Singleton
    abstract fun bindFoodLogRepository(impl: FoodLogRepositoryImpl): FoodLogRepository
}
