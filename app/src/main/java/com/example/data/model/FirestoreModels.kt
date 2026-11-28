package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val company: String = "",
    val industry: String = "",
    val monthlyBudget: Double = 0.0,
    val marketingGoal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class FirestoreCampaign(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val channel: String = "",
    val status: String = "Active",
    val spend: Double = 0.0,
    val revenue: Double = 0.0,
    val roas: Double = 0.0,
    val impressions: Long = 0L,
    val clicks: Long = 0L,
    val conversions: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class FirestoreClientAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val company: String = "",
    val contactName: String = "",
    val monthlyRetainer: Double = 0.0,
    val lifetimeValue: Double = 0.0,
    val adSpendUnderManagement: Double = 0.0,
    val paymentStatus: String = "Active",
    val relationshipHealth: String = "Stable",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class FirestoreChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user", // "user" or "model"
    val modelEngine: String = "Adaptive Intelligence Engine",
    val text: String = "",
    val groundingType: String = "none", // "none", "search", "maps"
    val searchSources: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
