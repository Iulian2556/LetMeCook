package com.example.letmecook.data.preferenceOptions

import com.example.letmecook.data.CustomException
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.tasks.await

class PreferenceOptionsRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : PreferenceOptionsRepository {
    private val _options = MutableStateFlow<Result<PreferenceOptions>?>(null)
    override val options: StateFlow<Result<PreferenceOptions>?> = _options.asStateFlow()

    init {
        fetchOptions()
    }

    private fun fetchOptions() {
        combine(
            firestore.collection(Collections.CULTURES).snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { it.toObject(Culture::class.java)?.copy(id = it.id) }.toSet()
            },
            firestore.collection(Collections.TYPES).snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { it.toObject(Type::class.java)?.copy(id = it.id) }.toSet()
            },
            firestore.collection(Collections.DIETARY_RESTRICTIONS).snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { it.toObject(DietaryRestriction::class.java)?.copy(id = it.id) }.toSet()
            },
            firestore.collection(Collections.INGREDIENTS).snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { it.toObject(Ingredient::class.java)?.copy(id = it.id) }.toSet()
            },
            firestore.collection(Collections.STORING_OPTIONS).snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { it.toObject(StoringOption::class.java)?.copy(id = it.id) }.toSet()
            }
        ) { cultures, types, dietaryRestrictions, ingredients, storingOptions ->
            Result.success(PreferenceOptions(
                cultures = cultures,
                types = types,
                dietaryRestrictions = dietaryRestrictions,
                ingredients = ingredients,
                storingOptions = storingOptions,
                allergies = ingredients
            ))
        }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load the preference options, please try again later", e)))
            }
            .onEach { newOptions ->
                _options.value = newOptions
            }
            .launchIn(CoroutineScope(Dispatchers.IO))
    }

}
