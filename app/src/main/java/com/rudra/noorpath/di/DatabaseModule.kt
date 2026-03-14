package com.rudra.noorpath.di

import android.content.Context
import com.rudra.noorpath.data.database.NoorPathDatabase
import com.rudra.noorpath.data.dao.*
import com.rudra.noorpath.data.preferences.PreferencesRepository
import com.rudra.noorpath.data.repository.PrayerLogRepository
import com.rudra.noorpath.domain.PrayerTimesManager
import com.rudra.noorpath.network.PrayerApiService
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
    fun provideDatabase(@ApplicationContext context: Context): NoorPathDatabase {
        return NoorPathDatabase.getDatabase(context)
    }

    @Provides
    fun provideSurahDao(database: NoorPathDatabase): SurahDao {
        return database.surahDao()
    }

    @Provides
    fun provideAyahDao(database: NoorPathDatabase): AyahDao {
        return database.ayahDao()
    }

    @Provides
    fun provideHadithDao(database: NoorPathDatabase): HadithDao {
        return database.hadithDao()
    }

    @Provides
    fun provideDuaDao(database: NoorPathDatabase): DuaDao {
        return database.duaDao()
    }

    @Provides
    fun providePrayerLogDao(database: NoorPathDatabase): PrayerLogDao {
        return database.prayerLogDao()
    }

    @Provides
    fun provideBookmarkDao(database: NoorPathDatabase): BookmarkDao {
        return database.bookmarkDao()
    }

    @Provides
    fun provideMosqueCacheDao(database: NoorPathDatabase): MosqueCacheDao {
        return database.mosqueCacheDao()
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(@ApplicationContext context: Context): PreferencesRepository {
        return PreferencesRepository(context)
    }

    @Provides
    @Singleton
    fun providePrayerLogRepository(prayerLogDao: PrayerLogDao): PrayerLogRepository {
        return PrayerLogRepository(prayerLogDao)
    }

    @Provides
    @Singleton
    fun providePrayerTimesManager(
        @ApplicationContext context: Context,
        preferencesRepository: PreferencesRepository,
        prayerLogRepository: PrayerLogRepository,
        prayerApiService: PrayerApiService
    ): PrayerTimesManager {
        return PrayerTimesManager(context, preferencesRepository, prayerLogRepository, prayerApiService)
    }
}
