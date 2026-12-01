package com.example.vk.di

import android.content.Context
import androidx.room.Room
import com.example.vk.data.appdetails.AppDatabase
import com.example.vk.data.appdetails.AppDetailsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "vk.db").build()

    @Provides
    fun provideAppDetailsDao(database: AppDatabase): AppDetailsDao = database.appDetailsDao()
}
