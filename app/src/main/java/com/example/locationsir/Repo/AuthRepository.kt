package com.example.locationsir.Repo

import com.example.locationsir.Model.AppUsers
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun signIn(email: String, pass: String): Result<FirebaseUser?> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(authResult.user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, pass: String, username: String): Result<FirebaseUser?> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val user = authResult.user

            user?.let {
                val appUser = AppUsers(
                    userId = it.uid,
                    email = email,
                    username = username,
                    latitude = null,
                    longitude = null
                )
                // Save user object in Firestore under 'users' collection
                firestore.collection("users").document(it.uid).set(appUser).await()
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // Fetch all users from Firestore
    suspend fun getAppUsers(): Result<List<AppUsers>> {
        return try {
            val snapshot = firestore.collection("users").get().await()
            val usersList = snapshot.toObjects(AppUsers::class.java)
            Result.success(usersList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun updateUserLocation(lat: Double, long: Double): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(Exception("User not logged in"))
        return try {
            firestore.collection("users").document(currentUser.uid)
                .update(mapOf("latitude" to lat, "longitude" to long))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // Fetch current logged-in user profile
    suspend fun getCurrentUserProfile(): Result<AppUsers?> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val user = snapshot.toObject(AppUsers::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Update current username
    suspend fun updateUsername(newUsername: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            firestore.collection("users").document(uid)
                .update("username", newUsername)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Logout session
    fun logout() {
        auth.signOut()
    }
}