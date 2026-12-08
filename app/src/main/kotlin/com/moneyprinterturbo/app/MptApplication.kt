package com.moneyprinterturbo.app

import android.app.Application
import com.moneyprinterturbo.storage.data.database.MptDatabase
import com.moneyprinterturbo.storage.data.repository.ProjectRepository

class MptApplication : Application() {
    val database: MptDatabase = MptDatabase.create(this)
    val projectRepository: ProjectRepository = ProjectRepository(database)

    companion object {
        lateinit var instance: MptApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
