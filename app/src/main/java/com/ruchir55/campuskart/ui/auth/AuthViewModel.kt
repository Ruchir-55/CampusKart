package com.ruchir55.campuskart.ui.auth

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.AuthResult
import com.ruchir55.campuskart.data.model.User
import com.ruchir55.campuskart.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _loginState = MutableLiveData<AuthResult<User>?>()
    val loginState: LiveData<AuthResult<User>?> = _loginState

    private val _registerState = MutableLiveData<AuthResult<User>?>()
    val registerState: LiveData<AuthResult<User>?> = _registerState

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    fun getCurrentUser(): User? {
        return authRepository.currentUser
    }

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        if (trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _loginState.value = AuthResult.Error("Invalid email", R.string.invalid_email)
            return
        }

        if (trimmedPassword.length < 6) {
            _loginState.value = AuthResult.Error("Password too short", R.string.password_too_short)
            return
        }

        _loginState.value = AuthResult.Loading
        viewModelScope.launch {
            val result = authRepository.signIn(trimmedEmail, trimmedPassword)
            _loginState.value = result
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        val trimmedConfirm = confirmPassword.trim()

        if (trimmedName.isEmpty()) {
            _registerState.value = AuthResult.Error("Name required", R.string.name_required)
            return
        }

        if (trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _registerState.value = AuthResult.Error("Invalid email", R.string.invalid_email)
            return
        }

        if (trimmedPassword.length < 6) {
            _registerState.value = AuthResult.Error("Password too short", R.string.password_too_short)
            return
        }

        if (trimmedPassword != trimmedConfirm) {
            _registerState.value = AuthResult.Error("Passwords do not match", R.string.password_mismatch)
            return
        }

        _registerState.value = AuthResult.Loading
        viewModelScope.launch {
            val result = authRepository.signUp(trimmedName, trimmedEmail, trimmedPassword)
            _registerState.value = result
        }
    }

    fun logout() {
        authRepository.signOut()
    }

    fun resetLoginState() {
        _loginState.value = null
    }

    fun resetRegisterState() {
        _registerState.value = null
    }
}
