package com.sregfenterprises.corruptchairman.ui.mainscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.ClubDatabase
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.viewmodel.FixturesViewModel
import com.sregfenterprises.corruptchairman.viewmodel.LeagueFixturesViewModel
import com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.fixtures.FixturesScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.clubactivitiesscreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables.LeagueSelectionScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables.LeagueTableScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.chairmanactivities.ChairmanActivitiesScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.chairmanactivities.ChairmanProfileScreen
import java.time.format.DateTimeFormatter

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    clubRepository: ClubRepository,
    myClub: Club,
    calendar: GameCalendarManager
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Create FixtureRepository from Room database DAO
    val fixtureRepository = remember {
        val dao = ClubDatabase.getDatabase(context).fixtureDao()
        FixtureRepository(dao)
    }

    // User-club-specific ViewModel
    val fixturesViewModel: FixturesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FixturesViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return FixturesViewModel(clubRepository, fixtureRepository, calendar) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    )

    // League-wide ViewModel for Advance Day
    val leagueFixturesViewModel: LeagueFixturesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(LeagueFixturesViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return LeagueFixturesViewModel(fixtureRepository, calendar) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    )

    // Load fixtures for user's club
    LaunchedEffect(myClub) {
        fixturesViewModel.loadFixtures(myClub)
    }

    // Load all league fixtures for day advancement
    LaunchedEffect(Unit) {
        leagueFixturesViewModel.loadAllFixtures()
    }

    NavHost(navController = navController, startDestination = "mainHome") {

        composable("mainHome") {
            MainHomeContent(
                modifier = modifier,
                onChairmanActivities = { navController.navigate("chairmanActivities") },
                onClubActivities = { navController.navigate("clubActivities") },
                currentClub = myClub,
                fixturesViewModel = fixturesViewModel,
                leagueFixturesViewModel = leagueFixturesViewModel,
                calendar = calendar
            )
        }

        composable("chairmanActivities") {
            ChairmanActivitiesScreen(
                onBack = { navController.popBackStack() },
                onProfileClicked = { navController.navigate("chairmanProfile") }
            )
        }

        composable("chairmanProfile") {
            ChairmanProfileScreen(onBack = { navController.popBackStack() })
        }

        composable("clubActivities") {
            clubactivitiesscreen(
                onBack = { navController.popBackStack() },
                onProfileClicked = {},
                onLeagueTables = { navController.navigate("league_selection") },
                onFixtures = { navController.navigate("fixtures") }
            )
        }

        composable("league_selection") {
            LeagueSelectionScreen(
                clubRepository = clubRepository,
                onLeagueSelected = { league ->
                    navController.navigate("league_table/$league")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("league_table/{leagueName}") { entry ->
            val leagueName = entry.arguments?.getString("leagueName") ?: ""
            LeagueTableScreen(
                leagueName = leagueName,
                fixtureRepository = fixtureRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable("fixtures") {
            FixturesScreen(
                clubRepository = clubRepository,
                fixtureRepository = fixtureRepository,
                myClub = myClub,
                calendar = calendar,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MainHomeContent(
    modifier: Modifier = Modifier,
    onChairmanActivities: () -> Unit,
    onClubActivities: () -> Unit,
    currentClub: Club,
    fixturesViewModel: FixturesViewModel,
    leagueFixturesViewModel: LeagueFixturesViewModel,
    calendar: GameCalendarManager
) {
    val fixtures by fixturesViewModel.fixtures.collectAsState()
    val currentDate by calendar.currentDate.collectAsState()
    val formatter = DateTimeFormatter.ofPattern("EEE dd.MM.yyyy")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(Modifier.height(16.dp))
        Text(text = currentClub.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(android.graphics.Color.parseColor(currentClub.kitColor)))
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onChairmanActivities,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { Text("Chairman Activities") }

        Button(
            onClick = onClubActivities,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { Text("Club Activities") }

        Spacer(Modifier.height(24.dp))

        // ADVANCE DAY button → now uses LeagueFixturesViewModel
        Button(
            onClick = {
                leagueFixturesViewModel.simulateTodayFixtures()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = fixtures.isNotEmpty()
        ) {
            Text("Advance Day")
        }

        Spacer(Modifier.height(12.dp))
        Text("Current Date: ${currentDate.format(formatter)}")
    }
}
