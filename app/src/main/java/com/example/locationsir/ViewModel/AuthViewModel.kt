package com.example.locationsir.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationsir.Model.AppUsers
import com.example.locationsir.Repo.AuthRepository
import com.example.locationsir.UiState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _signInState = MutableStateFlow<UiState<FirebaseUser?>>(UiState.Idle)
    val signInState: StateFlow<UiState<FirebaseUser?>> = _signInState

    private val _signUpState = MutableStateFlow<UiState<FirebaseUser?>>(UiState.Idle)
    val signUpState: StateFlow<UiState<FirebaseUser?>> = _signUpState

    private val _usersListState = MutableStateFlow<UiState<List<AppUsers>>>(UiState.Idle)
    val usersListState: StateFlow<UiState<List<AppUsers>>> = _usersListState

    private val _locationUpdateState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val locationUpdateState: StateFlow<UiState<Unit>> = _locationUpdateState
    private val _updateUsernameState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val updateUsernameState: StateFlow<UiState<Unit>> = _updateUsernameState
    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _signInState.value = UiState.Error("Fields cannot be empty")
            return
        }

        viewModelScope.launch {
            _signInState.value = UiState.Loading
            val result = repository.signIn(email, pass)
            result.fold(
                onSuccess = { user -> _signInState.value = UiState.Success(user) },
                onFailure = { e ->
                    _signInState.value = UiState.Error(e.localizedMessage ?: "Sign In Failed")
                }
            )
        }
    }

    fun signUp(email: String, pass: String, username: String) {
        if (email.isBlank() || pass.isBlank() || username.isBlank()) {
            _signUpState.value = UiState.Error("Fields cannot be empty")
            return
        }

        viewModelScope.launch {
            _signUpState.value = UiState.Loading
            val result = repository.signUp(email, pass, username)
            result.fold(
                onSuccess = { user -> _signUpState.value = UiState.Success(user) },
                onFailure = { e ->
                    _signUpState.value = UiState.Error(e.localizedMessage ?: "Sign Up Failed")
                }
            )
        }
    }


    fun updateLocation(lat: Double, long: Double) {
        viewModelScope.launch {
            _locationUpdateState.value = UiState.Loading
            val result = repository.updateUserLocation(lat, long)
            result.fold(
                onSuccess = {
                    _locationUpdateState.value = UiState.Success(Unit)
                    fetchUsers() // Refresh friend list dynamically after updating location
                },
                onFailure = { e ->
                    _locationUpdateState.value = UiState.Error(e.localizedMessage ?: "Failed to update location")
                }
            )
        }
    }
    fun fetchUsers() {
        viewModelScope.launch {
            _usersListState.value = UiState.Loading
            val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            val result = repository.getAppUsers()
            result.fold(
                onSuccess = { users ->
                    // Filter out current user from RecyclerView
                    val friendList = users.filter { it.userId != currentUid }
                    _usersListState.value = UiState.Success(friendList)
                },
                onFailure = { e ->
                    _usersListState.value = UiState.Error(e.localizedMessage ?: "Failed to load users")
                }
            )
        }
    }

    fun updateUsername(newUsername: String) {
        if (newUsername.isBlank()) {
            _updateUsernameState.value = UiState.Error("Username cannot be empty")
            return
        }
        viewModelScope.launch {
            _updateUsernameState.value = UiState.Loading
            val result = repository.updateUsername(newUsername)
            result.fold(
                onSuccess = { _updateUsernameState.value = UiState.Success(Unit) },
                onFailure = { e -> _updateUsernameState.value = UiState.Error(e.localizedMessage ?: "Update failed") }
            )
        }
    }

    fun logout() {
        repository.logout()
    }
}