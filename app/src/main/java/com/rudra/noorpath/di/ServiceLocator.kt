package com.rudra.noorpath.di

import android.content.Context
import androidx.room.Room
import com.rudra.noorpath.data.dao.AyahDao
import com.rudra.noorpath.data.dao.DuaDao
import com.rudra.noorpath.data.dao.HadithDao
import com.rudra.noorpath.data.dao.PrayerLogDao
import com.rudra.noorpath.data.dao.SurahDao
import com.rudra.noorpath.data.database.NoorPathDatabase
import com.rudra.noorpath.data.preferences.PreferencesRepository
import com.rudra.noorpath.data.repository.AyahRepository
import com.rudra.noorpath.data.repository.AudioRepository
import com.rudra.noorpath.data.repository.DuaRepository
import com.rudra.noorpath.data.repository.HadithRepository
import com.rudra.noorpath.data.repository.PrayerLogRepository
import com.rudra.noorpath.data.repository.SurahRepository

object ServiceLocator {
    private var database: NoorPathDatabase? = null
    private var preferencesRepository: PreferencesRepository? = null
    private var surahRepository: SurahRepository? = null
    private var ayahRepository: AyahRepository? = null
    private var audioRepository: AudioRepository? = null
    private var hadithRepository: HadithRepository? = null
    private var duaRepository: DuaRepository? = null
    private var prayerLogRepository: PrayerLogRepository? = null

    fun provideDatabase(context: Context): NoorPathDatabase {
        return database ?: Room.databaseBuilder(
            context.applicationContext,
            NoorPathDatabase::class.java,
            "noorpath_database"
        ).build().also { database = it }
    }

    fun providePreferencesRepository(context: Context): PreferencesRepository {
        return preferencesRepository ?: PreferencesRepository(context).also { preferencesRepository = it }
    }

    fun provideSurahRepository(context: Context): SurahRepository {
        return surahRepository ?: SurahRepository(
            provideDatabase(context).surahDao()
        ).also { surahRepository = it }
    }

    fun provideAyahRepository(context: Context): AyahRepository {
        return ayahRepository ?: AyahRepository(
            provideDatabase(context).ayahDao()
        ).also { ayahRepository = it }
    }

    fun provideAudioRepository(context: Context): AudioRepository {
        return audioRepository ?: AudioRepository(
            provideDatabase(context).ayahDao()
        ).also { audioRepository = it }
    }

    fun provideHadithRepository(context: Context): HadithRepository {
        return hadithRepository ?: HadithRepository(
            provideDatabase(context).hadithDao()
        ).also { hadithRepository = it }
    }

    fun provideDuaRepository(context: Context): DuaRepository {
        return duaRepository ?: DuaRepository(
            provideDatabase(context).duaDao()
        ).also { duaRepository = it }
    }

    fun providePrayerLogRepository(context: Context): PrayerLogRepository {
        return prayerLogRepository ?: PrayerLogRepository(
            provideDatabase(context).prayerLogDao()
        ).also { prayerLogRepository = it }
    }
}
