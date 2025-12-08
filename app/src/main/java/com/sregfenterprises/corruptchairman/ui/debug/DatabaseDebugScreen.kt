package com.sregfenterprises.corruptchairman.ui.debug

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture
import kotlinx.coroutines.launch

@Composable
fun DatabaseDebugScreen(
    clubRepository: ClubRepository,
    fixtureRepository: FixtureRepository,
    onBack: () -> Unit
) {
    val TAG = "DB_DEBUG"

    var clubs by remember { mutableStateOf<List<Club>>(emptyList()) }
    var fixtures by remember { mutableStateOf<List<Fixture>>(emptyList()) }
    var fixtureLeagues by remember { mutableStateOf<List<String>>(emptyList()) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(true) {
        // Load clubs
        clubRepository.getAllClubs().collect { list ->
            clubs = list
        }
    }

    LaunchedEffect(true) {
        // Load all fixtures by reading distinct leagues first
        fixtureRepository.getDistinctFixtureLeagues().collect { leagues ->
            fixtureLeagues = leagues

            // For each league, load fixtures
            val allFixtures = mutableListOf<Fixture>()
            leagues.forEach { league ->
                fixtureRepository.getFixturesByLeague(league).collect { fxs ->
                    allFixtures.addAll(fxs)
                }
            }
            fixtures = allFixtures
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("DATABASE DEBUG", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(12.dp))

        Text("Clubs Loaded: ${clubs.size}")
        LazyColumn {
            items(clubs) { club ->
                Text("Club: ${club.name} | League: '${club.league}'")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Fixture Leagues (Raw): ${fixtureLeagues.size}")
        fixtureLeagues.forEach { lg ->
            Text("Fixture League Found: '$lg'")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Fixtures Loaded: ${fixtures.size}")
        LazyColumn {
            items(fixtures) { f ->
                Text(
                    "FX: ${f.homeTeam} vs ${f.awayTeam} | League: '${f.league}' | Week: ${f.week} | Played: ${f.played}"
                )
            }
        }
    }
}
