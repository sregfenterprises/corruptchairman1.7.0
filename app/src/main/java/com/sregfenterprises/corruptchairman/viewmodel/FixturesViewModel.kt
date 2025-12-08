package com.sregfenterprises.corruptchairman.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.model.FixtureGenerator
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FixturesViewModel(
    private val clubRepository: ClubRepository,
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager
) : ViewModel() {

    private val TAG = "FIXTURES_VIEWMODEL"

    private val _fixtures = MutableStateFlow<List<Fixture>>(emptyList())
    val fixtures: StateFlow<List<Fixture>> = _fixtures

    private var userClub: Club? = null

    /**
     * Load or generate fixtures (Fixture-only version)
     */
    fun loadFixtures(myClub: Club) {
        viewModelScope.launch {
            userClub = myClub

            Log.d(TAG, "Loading fixtures for: ${myClub.name} | League: ${myClub.league}")

            val existing = fixtureRepository.getFixturesByLeague(myClub.league).first()

            if (existing.isNotEmpty()) {
                Log.d(TAG, "Existing fixtures found: ${existing.size}")
                _fixtures.value = existing
                    .filter { it.homeTeam == myClub.name || it.awayTeam == myClub.name }
                    .sortedBy { it.date }
                return@launch
            }

            // No fixtures → generate
            val allClubs = clubRepository.getAllClubs().first()
            val leagueClubs = allClubs.filter { it.league == myClub.league }

            if (leagueClubs.size < 2) {
                Log.e(TAG, "Not enough clubs to generate fixtures!")
                return@launch
            }

            Log.d(TAG, "Generating new fixtures for league ${myClub.league}")

            // ⬇⬇⬇ FIXED — Use FIXTURE version
            val newFixtures = FixtureGenerator.generateLeagueFixturesAsFixtures(leagueClubs)

            fixtureRepository.saveFixtures(newFixtures)

            _fixtures.value = newFixtures
                .filter { it.homeTeam == myClub.name || it.awayTeam == myClub.name }
                .sortedBy { it.date }
        }
    }

    /**
     * Update fixtures after match simulation
     */
    fun updateFixturesAfterSimulation(simulated: List<Fixture>) {
        viewModelScope.launch {
            simulated.forEach { fixtureRepository.updateFixture(it) }

            val club = userClub ?: return@launch
            val updated = fixtureRepository.getFixturesByLeague(club.league).first()

            _fixtures.value = updated
                .filter { it.homeTeam == club.name || it.awayTeam == club.name }
                .sortedBy { it.date }
        }
    }

    fun getPlayerWeek(): Int = calendar.getCurrentWeek()
}
