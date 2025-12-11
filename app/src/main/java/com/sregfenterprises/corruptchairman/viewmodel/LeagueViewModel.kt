package com.sregfenterprises.corruptchairman.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.ClubDatabase
import com.sregfenterprises.corruptchairman.data.ClubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel to expose leagues for selection.
 * Leagues are derived directly from the clubs in the database.
 */
class LeagueViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "LEAGUE_VIEWMODEL"

    private val repo: ClubRepository

    private val _leagues = MutableStateFlow<List<String>>(emptyList())
    val leagues: StateFlow<List<String>> get() = _leagues

    init {
        // Initialize repository with clubDao, fixtureDao, and context
        val database = ClubDatabase.getDatabase(application)
        repo = ClubRepository(
            dao = database.clubDao(),
            fixtureDao = database.fixtureDao(),
            context = application
        )

        Log.d(TAG, "Initializing LeagueViewModel with JSON-assigned leagues")

        viewModelScope.launch {
            // Ensure database has clubs
            repo.initializeDataIfNeeded()

            // Get all clubs once
            val clubs = repo.getAllClubs().first()
            Log.d(TAG, "Clubs retrieved from repository: ${clubs.size}")
            clubs.forEach { club ->
                Log.d(TAG, "Club: ${club.name} | League stored: '${club.league}'")
            }

            if (clubs.isNotEmpty()) {
                // Extract unique league names from clubs, trim whitespace
                val leagueNames = clubs.map { it.league.trim() }.distinct()
                _leagues.value = leagueNames
                Log.d(TAG, "Leagues loaded: $leagueNames")
            } else {
                Log.d(TAG, "No clubs found, leagues list is empty")
            }
        }
    }
}
