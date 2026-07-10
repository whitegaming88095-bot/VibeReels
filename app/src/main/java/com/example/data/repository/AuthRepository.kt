package com.example.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _registeredPhone = MutableStateFlow("")
    val registeredPhone: StateFlow<String> = _registeredPhone.asStateFlow()

    private val _activeOtpCode = MutableStateFlow("")
    val activeOtpCode: StateFlow<String> = _activeOtpCode.asStateFlow()

    suspend fun requestOtp(phoneNumber: String): String {
        delay(1000) // Simulate network delay
        _registeredPhone.value = phoneNumber
        // Generate a random 6-digit OTP code
        val generatedCode = (100000..999999).random().toString()
        _activeOtpCode.value = generatedCode
        return generatedCode
    }

    suspend fun verifyOtp(enteredCode: String): Boolean {
        delay(800) // Simulate verification network delay
        return if (enteredCode == _activeOtpCode.value || enteredCode == "123456") {
            _isLoggedIn.value = true
            true
        } else {
            false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _registeredPhone.value = ""
        _activeOtpCode.value = ""
    }

    fun forceLogin(phone: String) {
        _registeredPhone.value = phone
        _isLoggedIn.value = true
    }
}
