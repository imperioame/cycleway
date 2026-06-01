package com.cycleway.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.cycleway.app.route.RouteRepository
import com.cycleway.app.settings.MobileSettingsRepository
import com.cycleway.app.sound.SoundManager
import com.cycleway.app.sound.VibrationManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cycleway_settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Singleton
    @Provides
    fun provideMobileSettingsRepository(dataStore: DataStore<Preferences>): MobileSettingsRepository {
        return MobileSettingsRepository(dataStore)
    }

    @Singleton
    @Provides
    fun provideRouteRepository(@ApplicationContext context: Context): RouteRepository {
        return RouteRepository(context)
    }

    @Singleton
    @Provides
    fun provideFusedLocationProviderClient(@ApplicationContext context: Context): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }

    @Singleton
    @Provides
    fun provideSoundManager(@ApplicationContext context: Context): SoundManager {
        return SoundManager(context)
    }

    @Singleton
    @Provides
    fun provideVibrationManager(@ApplicationContext context: Context): VibrationManager {
        return VibrationManager(context)
    }
}
