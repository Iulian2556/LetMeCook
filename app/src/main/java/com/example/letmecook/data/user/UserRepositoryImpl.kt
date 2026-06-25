package com.example.letmecook.data.user

import android.net.Uri
import android.util.Log
import com.example.letmecook.data.CustomException
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import androidx.core.net.toUri

class UserRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: com.google.firebase.storage.FirebaseStorage
) : UserRepository {

    private val usersCollection = firestore.collection(Collections.USERS)
    private val nicknamesCollection = firestore.collection(Collections.NICKNAMES)

    private fun normalizeNickname(nickname: String): String {
        return nickname.lowercase().replace(" ", "")
    }

    override fun getUserFlow(userId: String): Flow<Result<User?>> {

        return usersCollection.document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()){
                    Result.success(snapshot.toObject(User::class.java))
                }
                else{
                    Result.failure(CustomException("The user you are looking for seems not to exist, we are sorry"))
                }
            }.catch { e ->
            emit(Result.failure(CustomException("At the moment is not possible to load the user, please try again later", e)))
        }
    }

    override suspend fun getUserById(userId: String): Result<User>  {
        return try {
            val snapshot = usersCollection.document(userId).get().await()
            val user = snapshot.toObject(User::class.java)
            if (user != null){
                Result.success(user)
            }
            else{
                Result.failure(CustomException("The user you are looking for seems not to exist, we are sorry", cod = "USER_NOT_FOUND"))
            }
        } catch (e: Exception) {
            Result.failure(CustomException("At the moment is not possible to load the user, please try again later", e))
        }
    }

    override suspend fun updateUser(user: User): Result<Unit> {
        return try {
            usersCollection.document(user.id).set(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong updating the user, please try again", e))
        }
    }

    override suspend fun setUserPic(userId: String, photoUrl: String): Result<String> {
        return try {
            val userDocument = usersCollection.document(userId)
            val oldPhotoUrl = userDocument.get().await().toObject(User::class.java)?.profilePicUrl

            if (photoUrl.isBlank()) {
                deleteOldPhotoFromStorage(oldPhotoUrl)
                return Result.success("")
            }

            if (photoUrl.startsWith("http")) {
                return Result.success(photoUrl)
            }

            val timestamp = System.currentTimeMillis()
            val storageRef = firebaseStorage.reference.child("users/${userId}/profile_${timestamp}.jpg")
            val uri = photoUrl.toUri()
            storageRef.putFile(uri).await()

            val downloadUrl = storageRef.downloadUrl.await().toString()

            deleteOldPhotoFromStorage(oldPhotoUrl)

            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong uploading the image, please try again", e))
        }
    }

    private suspend fun deleteOldPhotoFromStorage(oldPhotoUrl: String?) {
        if (!oldPhotoUrl.isNullOrBlank() && oldPhotoUrl.contains("firebasestorage.googleapis.com")) {
            try {
                firebaseStorage.getReferenceFromUrl(oldPhotoUrl).delete().await()
            } catch (e: Exception) {
                Log.w("UserRepositoryImpl", "Could not delete old profile picture: ${e.message}")
            }
        }
    }

    override suspend fun isNicknameAvailable(nickname: String): Result<Boolean> {
        return try {
            val normalized = normalizeNickname(nickname)
            val doc = nicknamesCollection.document(normalized).get().await()
            Result.success(!doc.exists())
        } catch (e: Exception) {
            Result.failure(CustomException("Error checking nickname availability", e))
        }
    }

    override suspend fun setNickname(userId: String, oldNickname: String?, newNickname: String): Result<Unit> {
        return try {
            val normalizedNew = normalizeNickname(newNickname)
            val batch = firestore.batch()

            if (!oldNickname.isNullOrBlank()) {
                val normalizedOld = normalizeNickname(oldNickname)
                if (normalizedOld != normalizedNew) {
                    batch.delete(nicknamesCollection.document(normalizedOld))
                }
            }

            batch.set(nicknamesCollection.document(normalizedNew), mapOf("userId" to userId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Error updating nickname", e))
        }
    }
}
