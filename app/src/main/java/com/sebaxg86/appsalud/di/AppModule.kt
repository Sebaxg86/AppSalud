package com.sebaxg86.appsalud.di

import android.content.Context
import androidx.room.Room
import com.sebaxg86.appsalud.room.SaludDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SaludDatabase =
        Room.databaseBuilder(context, SaludDatabase::class.java, "appsalud.db").build()

    @Provides
    fun provideAccountDao(database: SaludDatabase) = database.accountDao()

    @Provides
    fun provideHealthDao(database: SaludDatabase) = database.healthDao()
}
