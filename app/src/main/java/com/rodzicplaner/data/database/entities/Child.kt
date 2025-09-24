package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "children")
data class Child(
    @PrimaryKey
    val id: String,
    val name: String,
    val birthDate: Date,
    val ageInMonths: Int,
    val ageInYears: Int,
    val profileImagePath: String? = null,
    val favoriteColor: String? = null,
    val preferredLanguage: String = "pl",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isActive: Boolean = true
)
