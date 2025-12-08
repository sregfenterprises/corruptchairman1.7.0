package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables

import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture

object LeagueTableGenerator {

    /**
     * Generates a league table from a list of fixtures.
     * If `clubs` is provided, stats are applied to them.
     * Otherwise, clubs are dynamically created from fixture teams.
     *
     * Sorting order: Points → Goal Difference → Goals For → Name
     */
    fun updateLeagueTable(fixtures: List<Fixture>, clubs: List<Club>? = null): List<Club> {
        // Build or reuse clubs list
        val leagueClubs = clubs?.map { it.copy() } ?: run {
            fixtures.flatMap { listOf(it.homeTeam, it.awayTeam) }
                .distinct()
                .map { Club(name = it) }
        }

        // Reset all stats
        leagueClubs.forEach { club ->
            club.played = 0
            club.won = 0
            club.drawn = 0
            club.lost = 0
            club.goalsFor = 0
            club.goalsAgainst = 0
            club.points = 0
        }

        // Apply only played fixtures (ignore null scores)
        fixtures.filter { it.homeGoals != null && it.awayGoals != null }
            .forEach { fixture ->
                val home = leagueClubs.find { it.name == fixture.homeTeam } ?: return@forEach
                val away = leagueClubs.find { it.name == fixture.awayTeam } ?: return@forEach

                val homeGoals = fixture.homeGoals!!
                val awayGoals = fixture.awayGoals!!

                home.played += 1
                away.played += 1

                home.goalsFor += homeGoals
                home.goalsAgainst += awayGoals

                away.goalsFor += awayGoals
                away.goalsAgainst += homeGoals

                when {
                    homeGoals > awayGoals -> {
                        home.won += 1
                        home.points += 3
                        away.lost += 1
                    }
                    homeGoals < awayGoals -> {
                        away.won += 1
                        away.points += 3
                        home.lost += 1
                    }
                    else -> {
                        home.drawn += 1
                        away.drawn += 1
                        home.points += 1
                        away.points += 1
                    }
                }
            }

        // Sort: Points → Goal Difference → Goals For → Name
        return leagueClubs.sortedWith(
            compareByDescending<Club> { it.points }
                .thenByDescending { it.goalsFor - it.goalsAgainst }
                .thenByDescending { it.goalsFor }
                .thenBy { it.name }
        )
    }
}
