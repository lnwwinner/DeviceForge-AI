package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VMProfileDao {
    @Query("SELECT * FROM vm_profiles ORDER BY id DESC")
    fun getAllProfiles(): Flow<List<VMProfile>>

    @Query("SELECT * FROM vm_profiles WHERE id = :id")
    fun getProfileById(id: Int): Flow<VMProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: VMProfile)

    @Query("DELETE FROM vm_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Int)
}
