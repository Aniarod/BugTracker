package com.example.bugtracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "issues")
data class Issue(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val title: String,

    val description: String,

    val priority: String = "Medium",

    val status: String = "Open",

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis(),

    val syncStatus: String = "PENDING",

    val isDeleted: Boolean = false
)
