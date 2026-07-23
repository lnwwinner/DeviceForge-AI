package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.VMProfile
import com.example.data.VMRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VMViewModel(private val repository: VMRepository) : ViewModel() {

    val allProfiles: StateFlow<List<VMProfile>> = repository.allProfiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertProfile(profile: VMProfile) = viewModelScope.launch {
        repository.insert(profile)
    }

    fun deleteProfile(id: Int) = viewModelScope.launch {
        repository.deleteById(id)
    }

    fun toggleVMState(profile: VMProfile) = viewModelScope.launch {
        repository.insert(profile.copy(isRunning = !profile.isRunning))
    }
}

class VMViewModelFactory(private val repository: VMRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VMViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VMViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
