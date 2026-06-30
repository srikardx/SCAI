package com.example.data

import kotlinx.coroutines.flow.Flow

class SCAIRepository(private val scaiDao: SCAIDao) {
    val configFlow: Flow<SCAIConfigEntity?> = scaiDao.getConfigFlow()
    val allLogsFlow: Flow<List<SCAITaskLogEntity>> = scaiDao.getAllLogsFlow()
    val allMemoriesFlow: Flow<List<SCAIMemoryEntity>> = scaiDao.getAllMemoriesFlow()

    suspend fun getOrInitializeConfig(): SCAIConfigEntity {
        val existing = scaiDao.getConfigDirect()
        if (existing == null) {
            val defaultConfig = SCAIConfigEntity()
            scaiDao.insertConfig(defaultConfig)
            return defaultConfig
        }
        return existing
    }

    suspend fun updateConfig(config: SCAIConfigEntity) {
        scaiDao.insertConfig(config.copy(id = 0)) // Force id to 0 to maintain single row
    }

    suspend fun insertLog(log: SCAITaskLogEntity) {
        scaiDao.insertLog(log)
    }

    suspend fun clearLogs() {
        scaiDao.clearLogs()
    }

    suspend fun insertMemory(memory: SCAIMemoryEntity) {
        scaiDao.insertMemory(memory)
    }

    suspend fun updateMemory(memory: SCAIMemoryEntity) {
        scaiDao.updateMemory(memory)
    }

    suspend fun deleteMemory(memory: SCAIMemoryEntity) {
        scaiDao.deleteMemory(memory)
    }

    suspend fun clearMemories() {
        scaiDao.clearMemories()
    }
}
