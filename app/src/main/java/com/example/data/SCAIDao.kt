package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SCAIDao {
    @Query("SELECT * FROM scai_config WHERE id = 0 LIMIT 1")
    fun getConfigFlow(): Flow<SCAIConfigEntity?>

    @Query("SELECT * FROM scai_config WHERE id = 0 LIMIT 1")
    suspend fun getConfigDirect(): SCAIConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: SCAIConfigEntity)

    @Query("SELECT * FROM scai_task_log ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<SCAITaskLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SCAITaskLogEntity)

    @Query("DELETE FROM scai_task_log")
    suspend fun clearLogs()

    @Query("SELECT * FROM scai_memory ORDER BY category ASC, keyName ASC")
    fun getAllMemoriesFlow(): Flow<List<SCAIMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: SCAIMemoryEntity)

    @Update
    suspend fun updateMemory(memory: SCAIMemoryEntity)

    @Delete
    suspend fun deleteMemory(memory: SCAIMemoryEntity)

    @Query("DELETE FROM scai_memory")
    suspend fun clearMemories()
}
