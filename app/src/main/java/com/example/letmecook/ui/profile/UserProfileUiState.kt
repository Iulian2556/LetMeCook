package com.example.letmecook.ui.profile

import com.example.letmecook.data.PreferenceState

data class UserProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val profilePicUrl: String = "",
    val nickname: String = "",
    val email: String = "",
    val cookingRole: String = "",
    val bio: String = "",
    val preferences: PreferenceState = PreferenceState()
)