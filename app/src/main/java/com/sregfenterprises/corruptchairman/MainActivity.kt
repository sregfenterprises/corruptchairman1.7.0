package com.sregfenterprises.corruptchairman

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.ClubDatabase
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.engine.LeagueManager
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.profile.UserProfileManager
import com.sregfenterprises.corruptchairman.profile.CreateProfileScreen
import com.sregfenterprises.corruptchairman.ui.clubdetail.ClubDetailScreen
import com.sregfenterprises.corruptchairman.ui.home.HomeScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.MainScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.chairmanactivities.ChairmanProfileScreen
import com.sregfenterprises.corruptchairman.ui.takeover.TakeoverTeamScreen
import com.sregfenterprises.corruptchairman.ui.theme.CorruptChairmanTheme
import com.sregfenterprises.corruptchairman.ui.welcome.WelcomeScreen
import com.sregfenterprises.corruptchairman.viewmodel.TakeoverViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var database: ClubDatabase
    private lateinit var repository: ClubRepository
    private lateinit var fixtureRepository: FixtureRepository
    private val gameCalendarManager by lazy { GameCalendarManager(application) }
    private var leagueManager: LeagueManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        UserProfileManager.init(application)

        // Initialize database and repositories
        database = ClubDatabase.getDatabase(this)
        repository = ClubRepository(
            dao = database.clubDao(),
            fixtureDao = database.fixtureDao(),
            context = application
        )
        fixtureRepository = FixtureRepository(database.fixtureDao())

        // Lazy TakeoverViewModel
        val takeoverViewModel: TakeoverViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(TakeoverViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return TakeoverViewModel(
                            fixtureDao = database.fixtureDao(),
                            context = application,
                            clubDao = database.clubDao()
                        ) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }

        // Compose state
        var fixturesReady by mutableStateOf(false)
        var currentScreen by mutableStateOf("welcome")
        var userHasProfile by mutableStateOf(UserProfileManager.hasProfile())
        var selectedClub by mutableStateOf<Club?>(null)

        lifecycleScope.launch(Dispatchers.IO) {
            // Initialize clubs if needed
            repository.initializeDataIfNeeded()
            val clubsAfterInit = database.clubDao().getAllClubs().first()
            Log.d("MainActivity", "DEBUG: Total clubs loaded: ${clubsAfterInit.size}")
            clubsAfterInit.forEach { club ->
                Log.d(
                    "MainActivity",
                    "DEBUG: Club: ${club.name} | League: ${club.league} | Country: ${club.country}"
                )
            }

            // Generate fixtures if none exist
            leagueManager = LeagueManager(database.clubDao(), database.fixtureDao())
            if (!leagueManager!!.hasAnyFixtures()) {
                Log.d("MainActivity", "Generating all league fixtures...")
                leagueManager!!.generateAllLeagueFixtures()
                Log.d("MainActivity", "Fixtures generated.")
            }

            // DEBUG: Log all fixtures once
            val fixtures = fixtureRepository.getAllFixtures().first()
            Log.d("MainActivity", "DEBUG: Total fixtures: ${fixtures.size}")
            fixtures.forEach { fixture ->
                Log.d(
                    "MainActivity",
                    "DEBUG: Fixture: ${fixture.homeTeam} vs ${fixture.awayTeam} | League: ${fixture.league} | Week: ${fixture.week} | Score: ${fixture.homeGoals}-${fixture.awayGoals}"
                )
            }

            // Switch to Main thread to update UI state
            launch(Dispatchers.Main) {
                fixturesReady = true
                val prefs = application.getSharedPreferences("game_data", MODE_PRIVATE)
                if (prefs.getBoolean("hasTakenOverClub", false)) {
                    selectedClub = Club(
                        name = prefs.getString("clubName", "") ?: "",
                        league = prefs.getString("league", "") ?: "",
                        continent = prefs.getString("continent", "") ?: "",
                        country = prefs.getString("country", "") ?: "",
                        population = prefs.getInt("population", 0),
                        city = prefs.getString("city", "") ?: "",
                        kitColor = prefs.getString("kitColor", "#FF0000") ?: "#FF0000"
                    )
                    currentScreen = "main"
                }
            }
        }

        // -----------------------------
        // Compose UI
        // -----------------------------
        setContent {
            CorruptChairmanTheme {
                if (!fixturesReady) {
                    Text(
                        text = "Initializing clubs and generating fixtures…",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    when (currentScreen) {
                        "welcome" -> WelcomeScreen(
                            onContinue = { currentScreen = if (userHasProfile) "home" else "createProfile" }
                        )
                        "createProfile" -> CreateProfileScreen(
                            clubRepository = repository,
                            onProfileCreated = {
                                userHasProfile = true
                                currentScreen = "home"
                            },
                            onBack = { currentScreen = "welcome" }
                        )
                        "home" -> HomeScreen(onTakeoverTeamClicked = { currentScreen = "takeover" })
                        "takeover" -> TakeoverTeamScreen(
                            viewModel = takeoverViewModel,
                            onBack = { currentScreen = "home" },
                            onClubSelected = { club ->
                                selectedClub = club
                                currentScreen = "summary"
                            }
                        )
                        "summary" -> selectedClub?.let { club ->
                            ClubDetailScreen(
                                club = club,
                                showTakeoverButton = true,
                                onTakeoverConfirmed = { currentScreen = "main" }
                            )
                        }
                        "main" -> selectedClub?.let { club ->
                            MainScreen(
                                clubRepository = repository,
                                myClub = club,
                                calendar = gameCalendarManager
                            )
                        }
                        "chairmanProfile" -> ChairmanProfileScreen(onBack = { currentScreen = "main" })
                    }
                }
            }
        }
    }
}
