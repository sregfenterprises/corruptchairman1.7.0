package com.sregfenterprises.corruptchairman.data

import android.util.Log
import com.sregfenterprises.corruptchairman.model.Fixture
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

class FixtureRepository(private val fixtureDao: FixtureDao) {

    private val TAG = "FIXTURE_REPO"

    /**
     * Get all fixtures for a specific league, ordered by week.
     * Returns a Flow so the UI can reactively update.
     */
    fun getFixturesByLeague(leagueName: String): Flow<List<Fixture>> {
        return fixtureDao.getFixturesByLeague(leagueName)
            .onEach { list ->
                Log.d(TAG, "DEBUG: getFixturesByLeague('$leagueName') returned ${list.size} fixtures")
                list.forEach { fixture ->
                    Log.d(
                        TAG,
                        "DEBUG: Fixture: ${fixture.homeTeam} vs ${fixture.awayTeam} | " +
                                "Score: ${fixture.homeGoals}-${fixture.awayGoals} | " +
                                "League: ${fixture.league} | Week: ${fixture.week}")
                }
            }
    }

    /**
     * NEW — Get ALL fixtures regardless of league.
     */
    fun getAllFixtures(): Flow<List<Fixture>> {
        return fixtureDao.getAllFixtures()
            .onEach { list ->
                Log.d(TAG, "DEBUG: getAllFixtures returned ${list.size} fixtures")
                list.forEach { fixture ->
                    Log.d(TAG, "DEBUG: Fixture: ${fixture.homeTeam} vs ${fixture.awayTeam} | League: ${fixture.league} | Week: ${fixture.week}")
                }
            }
    }

    /**
     * DEBUG ONLY — Get the raw league names stored inside fixtures.
     */
    fun getDistinctFixtureLeagues(): Flow<List<String>> {
        return fixtureDao.getDistinctFixtureLeagues()
            .onEach { list ->
                Log.d(TAG, "DEBUG: Distinct fixture leagues: $list")
            }
    }

    suspend fun saveFixtures(fixtures: List<Fixture>) {
        Log.d(TAG, "DEBUG: Saving ${fixtures.size} fixtures")
        fixtureDao.insertAll(fixtures)
    }

    suspend fun updateFixture(fixture: Fixture) {
        Log.d(TAG, "DEBUG: Updating fixture: ${fixture.homeTeam} vs ${fixture.awayTeam}")
        fixtureDao.updateFixture(fixture)
    }

    suspend fun deleteLeagueFixtures(leagueName: String) {
        Log.d(TAG, "DEBUG: Deleting all fixtures for league '$leagueName'")
        fixtureDao.deleteLeagueFixtures(leagueName)
    }
}
