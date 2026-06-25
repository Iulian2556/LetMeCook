package com.example.letmecook.data.user.utils

import com.example.letmecook.data.user.User

fun validateUser(
    user: User,
): UserValidation {
    var validation = UserValidation()

    val firstName = user.firstName.trim()
    val lastName = user.lastName.trim()
    val nickname = user.nickname.trim()
    val cookingRole = user.cookingRole.trim()
    val bio = user.bio

    if (firstName.isBlank() || firstName.length > 30) {
        validation = validation.copy(nameError = "Name cannot be empty, and must be less than 30 characters")
    }

    if (lastName.isBlank() || lastName.length > 30) {
        validation = validation.copy(surnameError = "Surname cannot be empty, and must be less than 30 characters")
    }

    if (nickname.isBlank() || nickname.length > 30) {
        validation = validation.copy(nicknameError = "Nickname cannot be empty, and must be less than 30 characters")
    }

    if (cookingRole.isBlank() || cookingRole.length > 30) {
        validation = validation.copy(cookingRoleError = "Cooking role cannot be empty, select one and try again")
    }

    if (bio.length > 150) {
        validation = validation.copy(bioError = "Bio cannot be longer than 150 characters")
    }

    return validation
}
