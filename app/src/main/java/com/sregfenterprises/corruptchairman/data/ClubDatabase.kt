package com.sregfenterprises.corruptchairman.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Match
import com.sregfenterprises.corruptchairman.model.Fixture

@Database(
    entities = [Club::class, Match::class, Fixture::class],
    version = 4, // bump version when adding/removing entities
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ClubDatabase : RoomDatabase() {

    abstract fun clubDao(): ClubDao
    abstract fun fixtureDao(): FixtureDao

    companion object {
        @Volatile
        private var INSTANCE: ClubDatabase? = null

        fun getDatabase(context: Context): ClubDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(
                context.applicationContext,
                ClubDatabase::class.java,
                "club_database"
            )
                .fallbackToDestructiveMigration()
                .build()
    }
}
