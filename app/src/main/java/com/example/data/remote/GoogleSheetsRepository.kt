package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.ClientEntity
import com.example.data.model.GoogleSheetsSyncState
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GoogleSheetsValueRange(
    val range: String? = null,
    val majorDimension: String? = "ROWS",
    val values: List<List<String>> = emptyList()
)

interface GoogleSheetsApi {
    @GET("v4/spreadsheets/{spreadsheetId}/values/{range}")
    suspend fun getSpreadsheetValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("key") apiKey: String? = null,
        @Header("Authorization") authHeader: String? = null
    ): GoogleSheetsValueRange

    @PUT("v4/spreadsheets/{spreadsheetId}/values/{range}")
    suspend fun updateSpreadsheetValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("valueInputOption") valueInputOption: String = "USER_ENTERED",
        @Query("key") apiKey: String? = null,
        @Header("Authorization") authHeader: String? = null,
        @Body body: GoogleSheetsValueRange
    ): GoogleSheetsValueRange
}

class GoogleSheetsRepository(
    private val apiKey: String = "AIzaSyDOMTjI3toELpwPyqW_t7n9srtatQ6OYJA",
    private val context: Context? = null
) {
    private val oAuthClientId: String
        get() = try {
            context?.getString(R.string.default_web_client_id) ?: ""
        } catch (e: Exception) {
            ""
        }
    private val api: GoogleSheetsApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://sheets.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GoogleSheetsApi::class.java)
    }

    /**
     * Converts a list of clients into Google Sheets row representation
     */
    fun formatClientsForSheets(clients: List<ClientEntity>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        // Header Row
        rows.add(
            listOf(
                "Client Name",
                "Email",
                "Company",
                "Industry",
                "Commercial Tier",
                "Payment Status",
                "Monthly Retainer ($)",
                "Total LTV ($)",
                "Start Date",
                "Tenure (Months)",
                "Long-Term Customer?",
                "Health Score",
                "Monthly Ad Spend Managed ($)",
                "Last Payment Date",
                "Commercial Notes"
            )
        )
        // Client Rows
        for (client in clients) {
            rows.add(
                listOf(
                    client.name,
                    client.email,
                    client.company,
                    client.industry,
                    client.tier,
                    client.paymentStatus,
                    client.monthlyRetainer.toString(),
                    client.totalLtv.toString(),
                    client.startDate,
                    client.tenureMonths.toString(),
                    if (client.isLongTerm) "YES (6+ mo)" else "NO (<6 mo)",
                    client.healthScore.toString(),
                    client.adSpendManaged.toString(),
                    client.lastPaymentDate,
                    client.notes
                )
            )
        }
        return rows
    }

    /**
     * Parses raw rows from Google Sheets into typed ClientEntity objects
     */
    fun parseRowsToClients(rows: List<List<String>>): List<ClientEntity> {
        if (rows.isEmpty()) return emptyList()

        val clients = mutableListOf<ClientEntity>()
        // Skip header row if first cell starts with "Client" or "Name"
        val startIndex = if (rows.firstOrNull()?.firstOrNull()?.contains("Client", ignoreCase = true) == true ||
            rows.firstOrNull()?.firstOrNull()?.contains("Name", ignoreCase = true) == true) 1 else 0

        for (i in startIndex until rows.size) {
            val row = rows[i]
            if (row.isEmpty() || row.firstOrNull().isNullOrBlank()) continue

            val name = row.getOrNull(0)?.trim() ?: "Client $i"
            val email = row.getOrNull(1)?.trim() ?: ""
            val company = row.getOrNull(2)?.trim() ?: name
            val industry = row.getOrNull(3)?.trim() ?: "General"
            val tier = row.getOrNull(4)?.trim() ?: "Growth Pro"
            val status = row.getOrNull(5)?.trim()?.uppercase(Locale.ROOT) ?: "PAYING"
            val retainer = row.getOrNull(6)?.replace("$", "")?.replace(",", "")?.toDoubleOrNull() ?: 3500.0
            val ltv = row.getOrNull(7)?.replace("$", "")?.replace(",", "")?.toDoubleOrNull() ?: (retainer * 6)
            val startDate = row.getOrNull(8)?.trim() ?: "2024-01-01"
            val tenure = row.getOrNull(9)?.trim()?.toIntOrNull() ?: 6
            val isLongTermStr = row.getOrNull(10)?.trim() ?: ""
            val isLongTerm = isLongTermStr.contains("YES", ignoreCase = true) || tenure >= 6
            val health = row.getOrNull(11)?.trim()?.toIntOrNull() ?: 90
            val adSpend = row.getOrNull(12)?.replace("$", "")?.replace(",", "")?.toDoubleOrNull() ?: (retainer * 8)
            val lastPayment = row.getOrNull(13)?.trim() ?: "2026-10-01"
            val notes = row.getOrNull(14)?.trim() ?: ""

            clients.add(
                ClientEntity(
                    id = 0,
                    name = name,
                    email = email,
                    company = company,
                    industry = industry,
                    tier = tier,
                    paymentStatus = if (status in listOf("PAYING", "TRIAL", "PAST_DUE", "CHURNED")) status else "PAYING",
                    monthlyRetainer = retainer,
                    totalLtv = ltv,
                    startDate = startDate,
                    tenureMonths = tenure,
                    isLongTermCustomer = isLongTerm,
                    healthScore = health,
                    adSpendManaged = adSpend,
                    sheetRowIndex = i + 1,
                    lastPaymentDate = lastPayment,
                    notes = notes
                )
            )
        }
        return clients
    }

    /**
     * Pulls data from live Google Sheets spreadsheet with graceful fallback
     */
    suspend fun syncFromGoogleSheets(
        spreadsheetId: String,
        sheetRange: String = "Paying_Clients!A1:O50",
        authToken: String? = null
    ): Result<List<ClientEntity>> = withContext(Dispatchers.IO) {
        try {
            val authHeader = authToken?.let { "Bearer $it" }
            val response = api.getSpreadsheetValues(
                spreadsheetId = spreadsheetId,
                range = sheetRange,
                apiKey = if (authHeader == null) apiKey else null,
                authHeader = authHeader
            )
            val clients = parseRowsToClients(response.values)
            Result.success(clients)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Pushes clients to Google Sheets
     */
    suspend fun exportToGoogleSheets(
        spreadsheetId: String,
        clients: List<ClientEntity>,
        sheetRange: String = "Paying_Clients!A1:O${clients.size + 1}",
        authToken: String? = null
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rows = formatClientsForSheets(clients)
            val authHeader = authToken?.let { "Bearer $it" }
            val body = GoogleSheetsValueRange(range = sheetRange, values = rows)
            api.updateSpreadsheetValues(
                spreadsheetId = spreadsheetId,
                range = sheetRange,
                apiKey = if (authHeader == null) apiKey else null,
                authHeader = authHeader,
                body = body
            )
            Result.success(clients.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val DEFAULT_SPREADSHEET_ID = "1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"
        const val DEFAULT_SHEET_TITLE = "AdVantage Commercial Clients & Revenue 2026"
    }
}
