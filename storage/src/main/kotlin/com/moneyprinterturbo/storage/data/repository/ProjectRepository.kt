package com.moneyprinterturbo.storage.data.repository

import com.moneyprinterturbo.storage.data.dao.ProjectDao
import com.moneyprinterturbo.storage.data.database.MptDatabase
import com.moneyprinterturbo.storage.data.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ProjectRepository(
    private val database: MptDatabase,
) {
    private val mutex = Mutex()

    fun projects(): Flow<List<ProjectEntity>> =
        database.projectDao().getAll()

    suspend fun createProject(name: String): ProjectEntity =
        mutex.withLock {
            val entity = ProjectEntity(
                name = name,
                createdAt = System.currentTimeMillis(),
                configJson = null,
            )
            val id = database.projectDao().insert(entity)
            return@withLock database.projectDao().getById(id).first() ?: entity
        }

    fun getProject(id: Long): Flow<ProjectEntity?> = database.projectDao().getById(id)

    suspend fun deleteProject(id: Long) {
        database.projectDao().deleteById(id)
    }
}
