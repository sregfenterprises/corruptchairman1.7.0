package com.sregfenterprises.corruptchairman.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "fixtures")
data class Fixture(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val homeTeam: String,
    val awayTeam: String,
    val league: String,
    val date: LocalDate,
    val matchTime: String,
    val homeGoals: Int? = null,
    val awayGoals: Int? = null,
    val played: Boolean = false,
    val week: Int
) {
    // Add aliases so ViewModel using Match-style property names still works
    val homeClubName: String
        get() = homeTeam

    val awayClubName: String
        get() = awayTeam
}
