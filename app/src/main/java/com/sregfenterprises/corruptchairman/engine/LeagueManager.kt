package com.sregfenterprises.corruptchairman.engine

import android.util.Log
import com.sregfenterprises.corruptchairman.data.ClubDao
import com.sregfenterprises.corruptchairman.data.FixtureDao
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.model.FixtureGenerator
import com.sregfenterprises.corruptchairman.model.FixtureSimulator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

class LeagueManager(
    private val clubDao: ClubDao,
    private val fixtureDao: FixtureDao
) {

    private val TAG = "LeagueManager"

    /**
     * Get all distinct leagues from the clubs table.
     */
    private suspend fun getAllLeagues(): List<String> = withContext(Dispatchers.IO) {
        clubDao.getAllClubs().first().map { it.league }.distinct()
    }

    /**
     * Get all clubs in a specific league (synchronously).
     */
    private suspend fun getClubsByLeagueOnce(league: String): List<Club> = withContext(Dispatchers.IO) {
        clubDao.getClubsByLeague(league).first()
    }

    /**
     * Generate fixtures for all leagues when starting a new game.
     */
    suspend fun generateAllLeagueFixtures() = withContext(Dispatchers.IO) {
        Log.d(TAG, "Starting generateAllLeagueFixtures()")

        val leagues = getAllLeagues()
        Log.d(TAG, "Found leagues: $leagues")

        for (league in leagues) {
            Log.d(TAG, "Processing league: $league")

            val clubs = getClubsByLeagueOnce(league)
            Log.d(TAG, "Found ${clubs.size} clubs in league $league: ${clubs.map { it.name }}")

            if (clubs.size < 2) {
                Log.d(TAG, "Skipping league $league: not enough clubs to generate fixtures")
                continue
            }

            val fixtures: List<Fixture> = FixtureGenerator.generateLeagueFixturesAsFixtures(clubs)
            Log.d(TAG, "Generated ${fixtures.size} fixtures for league $league")

            fixtureDao.insertAll(fixtures)
            Log.d(TAG, "Inserted ${fixtures.size} fixtures into DB for league $league")
        }

        Log.d(TAG, "Finished generateAllLeagueFixtures()")
    }

    /**
     * Simulate all fixtures scheduled for a given date.
     * Updates only scores and marks fixtures as played.
     */
    suspend fun simulateLeagueFixturesForDate(date: LocalDate) = withContext(Dispatchers.IO) {
        Log.d(TAG, "Simulating fixtures for date: $date")

        val allFixtures: List<Fixture> = fixtureDao.getAllFixtures().first()
        val fixturesToday = allFixtures.filter { it.date == date }
        Log.d(TAG, "Found ${fixturesToday.size} fixtures for $date")

        for (fixture in fixturesToday) {
            if (fixture.played) {
                Log.d(TAG, "Skipping already played fixture: ${fixture.homeTeam} vs ${fixture.awayTeam}")
                continue
            }
            val result = FixtureSimulator.simulateFixture(fixture)
            fixtureDao.updateFixture(result)
            Log.d(TAG, "Simulated fixture: ${fixture.homeTeam} ${result.homeGoals}-${result.awayGoals} ${fixture.awayTeam}")
        }
    }

    /**
     * Check if there are already any fixtures in the database.
     */
    suspend fun hasAnyFixtures(): Boolean = withContext(Dispatchers.IO) {
        val exists = fixtureDao.getAllFixtures().first().isNotEmpty()
        Log.d(TAG, "Checking for existing fixtures: $exists")
        exists
    }
}
