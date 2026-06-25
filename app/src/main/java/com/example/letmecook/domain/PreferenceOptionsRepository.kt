package com.example.letmecook.domain

import com.example.letmecook.data.preferenceOptions.PreferenceOptions
import kotlinx.coroutines.flow.StateFlow

interface PreferenceOptionsRepository {
    val options: StateFlow<Result<PreferenceOptions>?>
}
