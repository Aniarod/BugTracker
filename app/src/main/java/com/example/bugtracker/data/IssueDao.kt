
package com.example.bugtracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIssue(issue: Issue)

    @Query("""
        SELECT * FROM issues
        WHERE isDeleted = 0
        ORDER BY createdAt DESC
    """)
    fun getAllIssues(): Flow<List<Issue>>

    @Query("SELECT * FROM issues WHERE id = :id LIMIT 1")
    suspend fun getIssueById(id: String): Issue?

    @Update
    suspend fun updateIssue(issue: Issue)

    @Query("""
        UPDATE issues
        SET isDeleted = 1,
            syncStatus = 'PENDING',
            updatedAt = :timestamp
        WHERE id = :id
    """)
    suspend fun deleteIssue(
        id: String,
        timestamp: Long
    )

    @Query("""
        SELECT * FROM issues
        WHERE syncStatus = 'PENDING'
    """)
    suspend fun getPendingIssues(): List<Issue>

    @Query("""
        UPDATE issues
        SET syncStatus = 'SYNCED'
        WHERE id = :id AND updatedAt = :timestamp
    """)
    suspend fun markAsSynced(
        id: String,
        timestamp: Long
    )

    @Query("""
        DELETE FROM issues
        WHERE id = :id
        AND isDeleted = 1
        AND updatedAt = :timestamp
    """)
    suspend fun permanentlyDeleteIssue(
        id: String,
        timestamp: Long
    )
}
