package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.FirestoreCampaign
import com.example.data.model.FirestoreChatMessage
import com.example.data.model.FirestoreClientAccount
import com.example.data.model.FirestoreUserProfile
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        try {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            if (dbId.isNotBlank()) FirebaseFirestore.getInstance(dbId) else FirebaseFirestore.getInstance()
        } catch (t: Throwable) {
            FirebaseFirestore.getInstance()
        }
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun currentUserIdOrNull(): String? = auth.currentUser?.uid

    // User Profile
    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(FirestoreUserProfile::class.java) else null
                }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(profile: FirestoreUserProfile) {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        try {
            val payload = mapOf(
                "userId" to uid,
                "email" to (auth.currentUser?.email ?: profile.email),
                "displayName" to (auth.currentUser?.displayName ?: profile.displayName),
                "company" to profile.company,
                "industry" to profile.industry,
                "monthlyBudget" to profile.monthlyBudget,
                "marketingGoal" to profile.marketingGoal,
                "createdAt" to (profile.createdAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    // Campaigns
    fun observeCampaigns(): Flow<List<FirestoreCampaign>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/campaigns"
        emitAll(
            db.collection("users").document(uid).collection("campaigns")
                .snapshots()
                .map { snapshot -> snapshot.toObjects(FirestoreCampaign::class.java) }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveCampaign(campaign: FirestoreCampaign) {
        val uid = requireUserId()
        val campaignId = if (campaign.id.isNotBlank()) campaign.id else db.collection("users").document(uid).collection("campaigns").document().id
        val docRef = db.collection("users").document(uid).collection("campaigns").document(campaignId)
        try {
            val payload = mapOf(
                "id" to campaignId,
                "userId" to uid,
                "name" to campaign.name,
                "channel" to campaign.channel,
                "status" to campaign.status,
                "spend" to campaign.spend,
                "revenue" to campaign.revenue,
                "roas" to campaign.roas,
                "impressions" to campaign.impressions,
                "clicks" to campaign.clicks,
                "conversions" to campaign.conversions,
                "notes" to campaign.notes,
                "createdAt" to (campaign.createdAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    suspend fun deleteCampaign(campaignId: String) {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("campaigns").document(campaignId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // Clients
    fun observeClients(): Flow<List<FirestoreClientAccount>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/clients"
        emitAll(
            db.collection("users").document(uid).collection("clients")
                .snapshots()
                .map { snapshot -> snapshot.toObjects(FirestoreClientAccount::class.java) }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveClient(client: FirestoreClientAccount) {
        val uid = requireUserId()
        val clientId = if (client.id.isNotBlank()) client.id else db.collection("users").document(uid).collection("clients").document().id
        val docRef = db.collection("users").document(uid).collection("clients").document(clientId)
        try {
            val payload = mapOf(
                "id" to clientId,
                "userId" to uid,
                "company" to client.company,
                "contactName" to client.contactName,
                "monthlyRetainer" to client.monthlyRetainer,
                "lifetimeValue" to client.lifetimeValue,
                "adSpendUnderManagement" to client.adSpendUnderManagement,
                "paymentStatus" to client.paymentStatus,
                "relationshipHealth" to client.relationshipHealth,
                "notes" to client.notes,
                "createdAt" to (client.createdAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    // Chat Messages
    fun observeChatMessages(): Flow<List<FirestoreChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chat_messages"
        emitAll(
            db.collection("users").document(uid).collection("chat_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot -> snapshot.toObjects(FirestoreChatMessage::class.java) }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveChatMessage(message: FirestoreChatMessage) {
        val uid = requireUserId()
        val messageId = if (message.id.isNotBlank()) message.id else db.collection("users").document(uid).collection("chat_messages").document().id
        val docRef = db.collection("users").document(uid).collection("chat_messages").document(messageId)
        try {
            val payload = mutableMapOf<String, Any>(
                "id" to messageId,
                "userId" to uid,
                "role" to message.role,
                "modelEngine" to message.modelEngine,
                "text" to message.text,
                "groundingType" to message.groundingType,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun clearChatHistory() {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("chat_messages")
        try {
            val snapshot = colRef.get().await()
            val batch = db.batch()
            for (doc in snapshot.documents) {
                batch.delete(doc.reference)
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colRef.path)
            throw e
        }
    }
}
