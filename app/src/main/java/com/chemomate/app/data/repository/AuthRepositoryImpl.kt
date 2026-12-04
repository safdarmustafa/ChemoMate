package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.User
import com.chemomate.app.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestoreDataSource: FirestoreDataSource
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val isLoggedIn: Boolean
        get() = auth.currentUser != null

    override fun observeAuthState(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser != null)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, password: String): Result<User> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("Sign in failed")
        getOrCreateUserDoc(firebaseUser.uid, firebaseUser.displayName, firebaseUser.email)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<User> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: throw Exception("Sign up failed")
        val user = User(uid = uid, name = name, email = email, role = "patient")
        firestoreDataSource.usersCollection().document(uid).set(user).await()
        user
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val firebaseUser = result.user ?: throw Exception("Google sign in failed")
        getOrCreateUserDoc(firebaseUser.uid, firebaseUser.displayName, firebaseUser.email)
    }

    override suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    private suspend fun getOrCreateUserDoc(uid: String, name: String?, email: String?): User {
        val snapshot = firestoreDataSource.usersCollection().document(uid).get().await()
        val existing = snapshot.toObject(User::class.java)
        if (existing != null) return existing

        val user = User(uid = uid, name = name ?: "", email = email ?: "", role = "patient")
        firestoreDataSource.usersCollection().document(uid).set(user).await()
        return user
    }
}
