package com.example.data

import kotlinx.coroutines.flow.Flow

class VMRepository(private val vmDao: VMProfileDao) {
    val allProfiles: Flow<List<VMProfile>> = vmDao.getAllProfiles()

    fun getProfileById(id: Int): Flow<VMProfile?> = vmDao.getProfileById(id)

    suspend fun insert(profile: VMProfile) = vmDao.insertProfile(profile)

    suspend fun deleteById(id: Int) = vmDao.deleteProfileById(id)
}
