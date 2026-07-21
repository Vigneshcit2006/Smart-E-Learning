package com.l2m.elearning.data.local.dao

import androidx.room.*
import com.l2m.elearning.data.local.entity.OfflineProgressEntity

@Dao
interface OfflineProgressDao {
    @Query("SELECT * FROM offline_progress WHERE synced = 0")
    suspend fun getUnsynced(): List<OfflineProgressEntity>

    @Insert
    suspend fun insert(entity: OfflineProgressEntity)

    @Query("UPDATE offline_progress SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: Int)

    @Query("DELETE FROM offline_progress WHERE synced = 1")
    suspend fun clearSynced()
}
