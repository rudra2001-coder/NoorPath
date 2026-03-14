package com.rudra.noorpath.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.impl.Migration_3_4
import com.rudra.noorpath.data.dao.AyahDao
import com.rudra.noorpath.data.dao.BookmarkDao
import com.rudra.noorpath.data.dao.DuaDao
import com.rudra.noorpath.data.dao.HadithDao
import com.rudra.noorpath.data.dao.MosqueCacheDao
import com.rudra.noorpath.data.dao.PrayerLogDao
import com.rudra.noorpath.data.dao.SurahDao
import com.rudra.noorpath.data.database.entity.AyahEntity
import com.rudra.noorpath.data.database.entity.AyahFtsEntity
import com.rudra.noorpath.data.database.entity.BookmarkEntity
import com.rudra.noorpath.data.database.entity.DuaEntity
import com.rudra.noorpath.data.database.entity.HadithEntity
import com.rudra.noorpath.data.database.entity.MosqueCacheEntity
import com.rudra.noorpath.data.database.entity.PrayerLogEntity
import com.rudra.noorpath.data.database.entity.SurahEntity

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        AyahFtsEntity::class,
        HadithEntity::class,
        DuaEntity::class,
        PrayerLogEntity::class,
        BookmarkEntity::class,
        MosqueCacheEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class NoorPathDatabase : RoomDatabase() {
    abstract fun surahDao(): SurahDao
    abstract fun ayahDao(): AyahDao
    abstract fun hadithDao(): HadithDao
    abstract fun duaDao(): DuaDao
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun mosqueCacheDao(): MosqueCacheDao

    companion object {
        const val DATABASE_VERSION = 3
        
        val Migration_3_4 = object : Migration(3, 4, ) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS mosque_cache (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        address TEXT NOT NULL,
                        latitude REAL NOT NULL,
                        longitude REAL NOT NULL,
                        facilities TEXT NOT NULL DEFAULT '',
                        rating REAL,
                        lastUpdated INTEGER NOT NULL DEFAULT 0,
                        city TEXT NOT NULL DEFAULT '',
                        country TEXT NOT NULL DEFAULT '',
                        distance REAL
                    )
                """.trimIndent())

                // Create indexes for mosque_cache
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mosque_cache_latitude_longitude ON mosque_cache(latitude, longitude)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mosque_cache_city ON mosque_cache(city)")

                // Create indexes for ayah table
                database.execSQL("CREATE INDEX IF NOT EXISTS index_ayah_surahId ON ayah(surahId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_ayah_surahId_ayahNumber ON ayah(surahId, ayahNumber)")

                // Create indexes for bookmark table
                database.execSQL("CREATE INDEX IF NOT EXISTS index_bookmark_surahId_ayahNumber ON bookmark(surahId, ayahNumber)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_bookmark_type ON bookmark(type)")

                // Create index for surah table
                database.execSQL("CREATE INDEX IF NOT EXISTS index_surah_name ON surah(name)")
            }
        }

        @Volatile
        private var INSTANCE: NoorPathDatabase? = null

        fun getDatabase(context: Context): NoorPathDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoorPathDatabase::class.java,
                    "noorpath_database"
                )
                    .addMigrations(Migration_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}


