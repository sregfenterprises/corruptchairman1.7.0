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
    entities = [Club::class, Match::class, Fixture::class], // Added Fixture
    version = 3, // bump version because we added a new entity
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ClubDatabase : RoomDatabase() {

    abstract fun clubDao(): ClubDao
    abstract fun fixtureDao(): FixtureDao // <-- Added this

    companion object {
        @Volatile
        private var INSTANCE: ClubDatabase? = null

        fun getDatabase(context: Context): ClubDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClubDatabase::class.java,
                    "club_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
