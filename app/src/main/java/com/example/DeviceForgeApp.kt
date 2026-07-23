package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.VMRepository

class DeviceForgeApp : Application() {
    lateinit var database: AppDatabase
        private set
    
    lateinit var repository: VMRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "deviceforge_db"
        ).build()
        repository = VMRepository(database.vmProfileDao())
    }
}
