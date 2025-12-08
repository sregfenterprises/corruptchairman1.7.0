package com.sregfenterprises.corruptchairman.data

import androidx.room.*
import com.sregfenterprises.corruptchairman.model.Fixture
import kotlinx.coroutines.flow.Flow

@Dao
interface FixtureDao {

    // Get all fixtures for a league, ordered by week
    @Query("SELECT * FROM fixtures WHERE league = :leagueName ORDER BY week ASC")
    fun getFixturesByLeague(leagueName: String): Flow<List<Fixture>>

    // ⚠️ NEW — Get ALL fixtures from ALL leagues
    @Query("SELECT * FROM fixtures ORDER BY week ASC")
    fun getAllFixtures(): Flow<List<Fixture>>

    // Debug only — Read distinct league names stored in fixtures
    @Query("SELECT DISTINCT league FROM fixtures")
    fun getDistinctFixtureLeagues(): Flow<List<String>>

    // Insert or replace fixtures
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fixtures: List<Fixture>)

    // Update a single fixture (for edited scores)
    @Update
    suspend fun updateFixture(fixture: Fixture)

    // Delete all fixtures for a league (e.g., reset season)
    @Query("DELETE FROM fixtures WHERE league = :leagueName")
    suspend fun deleteLeagueFixtures(leagueName: String)
}
