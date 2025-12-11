package com.sregfenterprises.corruptchairman.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ClubRepository(
    private val dao: ClubDao,
    private val fixtureDao: FixtureDao,
    private val context: Context
) {

    private val TAG = "ClubRepository"

    // -----------------------------
    // CLUB OPERATIONS
    // -----------------------------

    suspend fun insertClubs(clubs: List<Club>) {
        dao.insertClubs(clubs)
    }

    suspend fun updateClub(club: Club) {
        dao.updateClub(club)
    }

    suspend fun updateClubs(clubs: List<Club>) {
        dao.updateClubs(clubs)
    }

    fun getContinents(): Flow<List<String>> = dao.getContinents()

    fun getCountriesByContinent(continent: String): Flow<List<String>> =
        dao.getCountriesByContinent(continent)

    fun getClubsByCountry(country: String): Flow<List<Club>> = dao.getClubsByCountry(country)

    fun getAllClubs(): Flow<List<Club>> = dao.getAllClubs()

    fun getClubsByLeague(leagueName: String): Flow<List<Club>> = dao.getClubsByLeague(leagueName)

    // -----------------------------
    // FIXTURE OPERATIONS
    // -----------------------------

    suspend fun getFixturesByLeague(league: String): List<Fixture> =
        fixtureDao.getFixturesByLeague(league).firstOrNull() ?: emptyList()

    suspend fun getAllFixtures(): List<Fixture> =
        fixtureDao.getAllFixtures().firstOrNull() ?: emptyList()

    suspend fun insertFixtures(fixtures: List<Fixture>) {
        fixtureDao.insertAll(fixtures)
    }

    suspend fun updateFixture(fixture: Fixture) {
        fixtureDao.updateFixture(fixture)
    }

    suspend fun deleteLeagueFixtures(league: String) {
        fixtureDao.deleteLeagueFixtures(league)
    }

    // -----------------------------
    // INITIALIZATION
    // -----------------------------
    suspend fun initializeDataIfNeeded() {
        val existingClubs = dao.getAllClubs().firstOrNull()
        if (existingClubs.isNullOrEmpty()) {
            try {
                // Read clubs.json from assets
                val inputStream = context.assets.open("clubs.json")
                val json = inputStream.bufferedReader().use { it.readText() }

                // Parse JSON into list of Club
                val type = object : TypeToken<List<Club>>() {}.type
                val defaultClubs: List<Club> = Gson().fromJson(json, type)

                insertClubs(defaultClubs)
                Log.d(TAG, "Loaded ${defaultClubs.size} clubs from clubs.json")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load clubs.json", e)
            }
        } else {
            Log.d(TAG, "Database already contains ${existingClubs.size} clubs")
        }
    }
}
