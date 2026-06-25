package com.example.letmecook.data.user

data class UserValidation(
    val nameError: String? = null,
    val surnameError: String? = null,
    val nicknameError: String? = null,
    val emailError: String? = null,
    val cookingRoleError: String? = null,
    val bioError: String? = null,
    val isValid: Boolean = true,
)