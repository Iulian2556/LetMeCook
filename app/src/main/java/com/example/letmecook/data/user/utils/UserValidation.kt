package com.example.letmecook.data.user.utils

data class UserValidation(
    val nameError: String? = null,
    val surnameError: String? = null,
    val nicknameError: String? = null,
    val cookingRoleError: String? = null,
    val bioError: String? = null,
) {
    val isValid: Boolean
        get() = nameError == null &&
                surnameError == null &&
                nicknameError == null &&
                cookingRoleError == null &&
                bioError == null
}