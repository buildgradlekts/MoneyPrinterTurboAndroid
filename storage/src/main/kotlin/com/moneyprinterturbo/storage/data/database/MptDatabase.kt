package com.moneyprinterturbo.storage.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.moneyprinterturbo.storage.data.entity.ProjectEntity

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class MptDatabase : RoomDatabase() {
    abstract fun projectDao(): com.moneyprinterturbo.storage.data.dao.ProjectDao

    companion object {
        const val DATABASE_NAME = "mpt_database"

        fun create(context: Context): MptDatabase =
            Room.databaseBuilder(context, MptDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration()
                .build()
    }
}
