package com.sregfenterprises.corruptchairman.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

object FixtureGenerator {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE dd.MM.yyyy", Locale.ENGLISH)

    /**
     * Generate Fixture objects directly from clubs.
     * Ensures:
     *  - No BYE fixtures leak into the output.
     *  - Dates, times, home/away balancing correct.
     */
    fun generateLeagueFixturesAsFixtures(
        clubs: List<Club>,
        firstMatchWeekend: LocalDate = LocalDate.of(2025, 9, 6)
    ): List<Fixture> {
        if (clubs.isEmpty()) return emptyList()

        val leagueName = clubs.first().league
        val matches = generateLeagueFixtures(clubs, leagueName, firstMatchWeekend)

        return matches
            .filter { it.homeClubName != "BYE" && it.awayClubName != "BYE" }
            .map { match ->
                Fixture(
                    homeTeam = match.homeClubName,
                    awayTeam = match.awayClubName,
                    league = match.league,
                    date = match.date,
                    matchTime = match.matchTime,
                    homeGoals = null,
                    awayGoals = null,
                    played = false,
                    week = match.week
                )
            }
    }

    /**
     * Core round-robin match generator.
     * BYE is used internally for scheduling but removed later.
     */
    fun generateLeagueFixtures(
        clubs: List<Club>,
        leagueName: String,
        firstMatchWeekend: LocalDate
    ): MutableList<Match> {

        val fixtures = mutableListOf<Match>()
        if (clubs.size < 2) return fixtures

        val clubList = clubs.shuffled().toMutableList()

        // Add BYE IF odd number
        if (clubList.size % 2 != 0)
            clubList.add(Club(name = "BYE", league = leagueName))

        val halfSize = clubList.size / 2

        fun rotate(list: MutableList<Club>) {
            val fixed = list.removeAt(0)
            val last = list.removeAt(list.size - 1)
            list.add(1, last)
            list.add(0, fixed)
        }

        val roundPairs = mutableListOf<List<Pair<Club, Club>>>()

        // First half
        for (round in 1 until clubList.size) {
            val pairs = mutableListOf<Pair<Club, Club>>()
            for (i in 0 until halfSize) {
                val home = clubList[i]
                val away = clubList[clubList.size - 1 - i]

                if (home.name != "BYE" && away.name != "BYE")
                    pairs.add(home to away)
            }
            roundPairs.add(pairs)
            rotate(clubList)
        }

        // Second half (reverse home/away)
        val secondHalf = roundPairs.map { pairs ->
            pairs.map { (h, a) -> a to h }
        }
        roundPairs.addAll(secondHalf)

        // Track streaks
        val homeStreak = mutableMapOf<String, Int>()
        val awayStreak = mutableMapOf<String, Int>()
        val MAX_STREAK = 3

        roundPairs.forEachIndexed { index, matches ->

            val weekNumber = index + 1
            val saturday = firstMatchWeekend.plusWeeks((weekNumber - 1).toLong())
            val sunday = saturday.plusDays(1)

            val saturdayTimes = mutableListOf("12:00", "14:00", "16:00", "18:00", "20:00")
            val sundayTimes = mutableListOf("12:00", "14:00", "16:00", "18:00")

            val totalMatches = matches.size
            val saturdayTarget = (totalMatches * 0.55).toInt()
            val sundayTarget = totalMatches - saturdayTarget

            val dateTimePool = mutableListOf<Pair<LocalDate, String>>()
            repeat(saturdayTarget) { if (saturdayTimes.isNotEmpty()) dateTimePool.add(saturday to saturdayTimes.removeAt(0)) }
            repeat(sundayTarget) { if (sundayTimes.isNotEmpty()) dateTimePool.add(sunday to sundayTimes.removeAt(0)) }
            dateTimePool.shuffle()

            matches.shuffled().forEach { (home, away) ->

                var finalHome = home
                var finalAway = away

                val hStreak = homeStreak.getOrDefault(home.name, 0)
                val aStreak = awayStreak.getOrDefault(away.name, 0)

                // Flip fixtures to avoid streak violations
                if (hStreak >= MAX_STREAK || aStreak >= MAX_STREAK) {
                    finalHome = away
                    finalAway = home
                }

                // update correct streaks
                if (finalHome == home) {
                    homeStreak[home.name] = hStreak + 1
                    awayStreak[home.name] = 0
                    awayStreak[away.name] = aStreak + 1
                    homeStreak[away.name] = 0
                } else {
                    homeStreak[away.name] = aStreak + 1
                    awayStreak[away.name] = 0
                    awayStreak[home.name] = hStreak + 1
                    homeStreak[home.name] = 0
                }

                val (matchDate, matchTime) =
                    if (dateTimePool.isNotEmpty()) dateTimePool.removeAt(0)
                    else saturday to "12:00"

                fixtures.add(
                    Match(
                        homeClubName = finalHome.name,
                        awayClubName = finalAway.name,
                        league = leagueName,
                        date = matchDate,
                        matchTime = matchTime,
                        competitionType = CompetitionType.LEAGUE,
                        homeGoals = null,
                        awayGoals = null,
                        played = false,
                        week = weekNumber
                    )
                )
            }
        }

        return fixtures
    }

    /**
     * Randomly simulate match results.
     * This produces Fixture objects ready for LeagueTableGenerator.
     */
    fun simulateMatchesForLeagueTable(
        fixtures: List<Match>,
        maxGoals: Int = 5
    ): List<Fixture> {

        return fixtures
            .filter { it.homeClubName != "BYE" && it.awayClubName != "BYE" }
            .map { match ->

                val homeGoals = Random.nextInt(0, maxGoals + 1)
                val awayGoals = Random.nextInt(0, maxGoals + 1)

                match.homeGoals = homeGoals
                match.awayGoals = awayGoals
                match.played = true

                Fixture(
                    homeTeam = match.homeClubName,
                    awayTeam = match.awayClubName,
                    league = match.league,
                    date = match.date,
                    matchTime = match.matchTime,
                    homeGoals = homeGoals,
                    awayGoals = awayGoals,
                    played = true,
                    week = match.week
                )
            }
    }
}
