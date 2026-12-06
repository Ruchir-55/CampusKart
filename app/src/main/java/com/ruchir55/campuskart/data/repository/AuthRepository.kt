package com.ruchir55.campuskart.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.AuthResult
import com.ruchir55.campuskart.data.model.User
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUser: User?
        get() = firebaseAuth.currentUser?.toUser()

    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    suspend fun signIn(email: String, password: String): AuthResult<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).awaitTask()
            val user = result.user?.toUser()
            if (user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error("Sign in failed.", R.string.auth_error_generic)
            }
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    suspend fun signUp(name: String, email: String, password: String): AuthResult<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).awaitTask()
            val firebaseUser = authResult.user
                ?: return AuthResult.Error("Account creation failed.", R.string.auth_error_generic)

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            firebaseUser.updateProfile(profileUpdates).awaitTask()

            AuthResult.Success(firebaseUser.toUser())
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    private fun handleAuthException(e: Exception): AuthResult.Error {
        return when (e) {
            is FirebaseAuthInvalidCredentialsException -> {
                AuthResult.Error(e.localizedMessage ?: "Invalid credentials", R.string.auth_error_wrong_password)
            }
            is FirebaseAuthInvalidUserException -> {
                AuthResult.Error(e.localizedMessage ?: "User not found", R.string.auth_error_user_not_found)
            }
            is FirebaseAuthUserCollisionException -> {
                AuthResult.Error(e.localizedMessage ?: "Email already in use", R.string.auth_error_email_in_use)
            }
            is FirebaseAuthWeakPasswordException -> {
                AuthResult.Error(e.localizedMessage ?: "Weak password", R.string.auth_error_weak_password)
            }
            else -> {
                AuthResult.Error(e.localizedMessage ?: "Authentication error", R.string.auth_error_generic)
            }
        }
    }

    private fun FirebaseUser.toUser(): User {
        return User(
            uid = uid,
            email = email,
            displayName = displayName
        )
    }

    private suspend fun <T> Task<T>.awaitTask(): T {
        return suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }
            addOnFailureListener { exception ->
                if (continuation.isActive) {
                    continuation.resumeWithException(exception)
                }
            }
            addOnCanceledListener {
                if (continuation.isActive) {
                    continuation.cancel()
                }
            }
        }
    }
}
