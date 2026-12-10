package com.example.kelompok1_nutritrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelompok1_nutritrack.data.auth.GoogleAuthClient
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val authClient = GoogleAuthClient(application.applicationContext)

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        try {
            val apps = FirebaseApp.getApps(application.applicationContext)
            if (apps.isNotEmpty()) {
                _currentUser.value = authClient.getSignedInUser()
                FirebaseAuth.getInstance().addAuthStateListener { firebaseAuth ->
                    _currentUser.value = firebaseAuth.currentUser
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun onSignInSuccess(user: FirebaseUser) {
        _currentUser.value = user
        _isLoading.value = false
        _errorMessage.value = null
    }

    fun signOut() {
        viewModelScope.launch {
            _isLoading.value = true
            authClient.signOut()
            _currentUser.value = null
            _isLoading.value = false
        }
    }
}
