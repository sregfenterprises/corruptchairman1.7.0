package com.sregfenterprises.corruptchairman.model

import kotlin.random.Random

object FixtureSimulator {

    /**
     * Simulate a single fixture with random goals for now.
     * Can be upgraded later with home advantage, team strength, etc.
     */
    fun simulateFixture(fixture: Fixture, maxGoals: Int = 5): Fixture {
        if (fixture.played) return fixture

        val homeGoals = Random.nextInt(0, maxGoals + 1)
        val awayGoals = Random.nextInt(0, maxGoals + 1)

        return fixture.copy(
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            played = true
        )
    }

    /**
     * Simulate all unplayed fixtures in a list
     */
    fun simulateFixtures(fixtures: List<Fixture>, maxGoals: Int = 5): List<Fixture> {
        return fixtures.map { simulateFixture(it, maxGoals) }
    }
}
