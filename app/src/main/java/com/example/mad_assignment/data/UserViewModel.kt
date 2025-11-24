package com.example.mad_assignment.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository, private val userId: Int?) : ViewModel() {

    val user: StateFlow<User?> = if (userId != null) {
        repository.getUserByIdFlow(userId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
    } else {
        repository.user.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
    }

    suspend fun updateUser(user: User): Long {
        return repository.insertOrUpdate(user)
    }

    suspend fun authenticate(username: String, password: String): User? {
        return repository.authenticate(username, password)
    }
}

class UserViewModelFactory(private val repository: UserRepository, private val userId: Int? = null) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(repository, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}