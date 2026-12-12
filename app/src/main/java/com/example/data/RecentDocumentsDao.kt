package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentDocumentsDao {
    @Query("SELECT * FROM recent_documents ORDER BY timestamp DESC")
    fun getAllRecentDocuments(): Flow<List<RecentDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: RecentDocument): Long

    @Update
    suspend fun updateDocument(document: RecentDocument)

    @Delete
    suspend fun deleteDocument(document: RecentDocument)

    @Query("DELETE FROM recent_documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM recent_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: Long): RecentDocument?

    @Query("DELETE FROM recent_documents WHERE timestamp < :thresholdTime")
    suspend fun deleteOlderThan(thresholdTime: Long)

    @Query("SELECT COUNT(*) FROM recent_documents WHERE timestamp >= :sinceTime")
    fun getOperationsCountSince(sinceTime: Long): Flow<Int>

    @Query("SELECT SUM(fileSizeBytes) FROM recent_documents WHERE timestamp >= :sinceTime")
    fun getTotalBytesProcessedSince(sinceTime: Long): Flow<Long?>
}
