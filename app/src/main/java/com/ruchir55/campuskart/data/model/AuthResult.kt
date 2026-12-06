package com.ruchir55.campuskart.data.model

sealed class AuthResult<out T> {
    object Loading : AuthResult<Nothing>()
    data class Success<out T>(val data: T) : AuthResult<T>()
    data class Error(val message: String, val stringResId: Int? = null) : AuthResult<Nothing>()
}
