package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val company: String,
    val industry: String,
    val tier: String = "Growth Pro", // "Enterprise Agency", "Growth Pro", "Starter Retainer", "Trial"
    val paymentStatus: String = "PAYING", // "PAYING", "TRIAL", "PAST_DUE", "CHURNED"
    val monthlyRetainer: Double = 3500.0,
    val totalLtv: Double = 42000.0,
    val startDate: String = "2024-03-01",
    val tenureMonths: Int = 18,
    val isLongTermCustomer: Boolean = true,
    val healthScore: Int = 92,
    val activeCampaignsCount: Int = 3,
    val adSpendManaged: Double = 45000.0,
    val sheetRowIndex: Int = -1,
    val lastPaymentDate: String = "2026-10-01",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val isPaying: Boolean
        get() = paymentStatus.equals("PAYING", ignoreCase = true)

    val isLongTerm: Boolean
        get() = isLongTermCustomer || tenureMonths >= 6
}

enum class CommercialLicenseTier(
    val title: String,
    val priceMonthly: String,
    val maxClients: Int,
    val hasSheetsSync: Boolean,
    val hasWhiteLabel: Boolean,
    val hasAiAudits: Boolean,
    val badgeLabel: String
) {
    FREE_STARTER(
        title = "Starter Consultant",
        priceMonthly = "$0 / mo",
        maxClients = 3,
        hasSheetsSync = false,
        hasWhiteLabel = false,
        hasAiAudits = true,
        badgeLabel = "Starter"
    ),
    COMMERCIAL_PRO(
        title = "Commercial Growth Pro",
        priceMonthly = "$149 / mo",
        maxClients = 20,
        hasSheetsSync = true,
        hasWhiteLabel = false,
        hasAiAudits = true,
        badgeLabel = "Commercial Pro"
    ),
    COMMERCIAL_AGENCY(
        title = "Commercial Agency Master",
        priceMonthly = "$499 / mo",
        maxClients = 150,
        hasSheetsSync = true,
        hasWhiteLabel = true,
        hasAiAudits = true,
        badgeLabel = "Agency Master"
    )
}

data class CommercialMetrics(
    val totalMrr: Double = 0.0,
    val totalArr: Double = 0.0,
    val payingClientsCount: Int = 0,
    val longTermCustomersCount: Int = 0,
    val trialClientsCount: Int = 0,
    val avgTenureMonths: Double = 0.0,
    val avgLtv: Double = 0.0,
    val totalAdSpendManaged: Double = 0.0,
    val retentionRatePercent: Double = 0.0
)

data class GoogleSheetsSyncState(
    val isConnected: Boolean = true,
    val spreadsheetId: String = "1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms",
    val spreadsheetTitle: String = "AdVantage Commercial Clients & Revenue 2026",
    val sheetName: String = "Paying_Clients",
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val isSyncing: Boolean = false,
    val lastSyncMessage: String = "OAuth authorized. Sheets synchronized successfully.",
    val syncedRowCount: Int = 8
)

data class CommercialInvoice(
    val id: String,
    val invoiceNumber: String,
    val clientName: String,
    val company: String,
    val amount: Double,
    val issueDate: String,
    val dueDate: String,
    val status: String, // "PAID", "SENT", "PENDING"
    val servicesSummary: String
)
