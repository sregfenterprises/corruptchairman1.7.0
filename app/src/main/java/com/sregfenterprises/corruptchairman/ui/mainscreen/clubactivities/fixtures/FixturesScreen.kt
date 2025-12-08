package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.fixtures

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture
import com.sregfenterprises.corruptchairman.viewmodel.FixturesViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FixturesScreen(
    clubRepository: ClubRepository,
    fixtureRepository: FixtureRepository,
    myClub: Club,
    calendar: GameCalendarManager,
    onBack: () -> Unit
) {
    val TAG = "FIXTURES_SCREEN"

    // Correct ViewModel injection
    val fixturesViewModel: FixturesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FixturesViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return FixturesViewModel(
                        clubRepository = clubRepository,
                        fixtureRepository = fixtureRepository,
                        calendar = calendar
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    )

    val fixtures by fixturesViewModel.fixtures.collectAsState()

    // Load fixtures when club changes
    LaunchedEffect(myClub) {
        fixturesViewModel.loadFixtures(myClub)
    }

    val currentWeek = calendar.getCurrentWeek()
    val dateFormatter = DateTimeFormatter.ofPattern("EEE dd.MM.yyyy", Locale.ENGLISH)

    // Fixtures (Fixture model, not Match)
    val sortedFixtures = fixtures.sortedBy { fixture ->
        val parts = fixture.matchTime.split(":")
        fixture.date.atTime(parts[0].toInt(), parts[1].toInt())
    }

    // Debug log
    LaunchedEffect(sortedFixtures) {
        Log.d(TAG, "User club: ${myClub.name} | League: ${myClub.league}")
        Log.d(TAG, "Fixtures loaded: ${sortedFixtures.size}")

        sortedFixtures.forEach { f ->
            Log.d(
                TAG,
                "Fixture: ${f.homeTeam} vs ${f.awayTeam} | League: ${f.league} | Date: ${f.date} | Week: ${f.week} | Played: ${f.played} | Score: ${f.homeGoals}-${f.awayGoals}"
            )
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

        Spacer(modifier = Modifier.height(16.dp))

        Text("Current Week: $currentWeek", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(16.dp))

        if (sortedFixtures.isEmpty()) {
            Text("No fixtures available.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn {
                itemsIndexed(sortedFixtures) { _, fixture ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val formattedDate = fixture.date.format(dateFormatter)

                        Text(
                            "$formattedDate ${fixture.matchTime} — ${fixture.homeTeam} vs ${fixture.awayTeam}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val score = if (fixture.played)
                            "${fixture.homeGoals} - ${fixture.awayGoals}"
                        else
                            "-  -"

                        Text(score, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
