package com.example.data.dao

import androidx.room.*
import com.example.data.model.Commitment
import kotlinx.coroutines.flow.Flow

@Dao
interface CommitmentDao {
    @Query("SELECT * FROM commitments ORDER BY dueDate ASC")
    fun getAllCommitments(): Flow<List<Commitment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommitment(commitment: Commitment)

    @Delete
    suspend fun deleteCommitment(commitment: Commitment)

    @Query("DELETE FROM commitments WHERE id = :id")
    suspend fun deleteCommitmentById(id: Int)

    @Query("UPDATE commitments SET status = :status WHERE id = :id")
    suspend fun updateCommitmentStatus(id: Int, status: String)

    @Query("DELETE FROM commitments")
    suspend fun clearAllCommitments()
}
