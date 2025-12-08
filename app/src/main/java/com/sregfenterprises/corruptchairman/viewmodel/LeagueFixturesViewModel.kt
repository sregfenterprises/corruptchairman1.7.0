package com.sregfenterprises.corruptchairman.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.model.FixtureSimulator
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LeagueFixturesViewModel(
    private val fixtureRepository: FixtureRepository,
    private val calendar: GameCalendarManager
) : ViewModel() {

    private val _allFixtures = MutableStateFlow<List<Fixture>>(emptyList())
    val allFixtures: StateFlow<List<Fixture>> = _allFixtures

    /**
     * Load all fixtures for the league
     */
    fun loadAllFixtures() {
        viewModelScope.launch {
            val fixtures = fixtureRepository.getAllFixtures().first()
            _allFixtures.value = fixtures.sortedBy { it.date }
        }
    }

    /**
     * Simulate all unplayed fixtures for today
     */
    fun simulateTodayFixtures() {
        viewModelScope.launch {
            val today = calendar.currentDate.value
            val todaysFixtures = _allFixtures.value.filter { !it.played && it.date == today }
            val simulated = FixtureSimulator.simulateFixtures(todaysFixtures)
            simulated.forEach { fixtureRepository.updateFixture(it) }

            // Refresh state after simulation
            _allFixtures.value = fixtureRepository.getAllFixtures().first().sortedBy { it.date }
            calendar.advanceDay()
        }
    }
}
