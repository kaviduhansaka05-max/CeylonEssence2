package com.example.ceylonessence.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Create DataStore instance
val Context.paymentDataStore by preferencesDataStore(name = "payment_info")

class PaymentDataStore(private val context: Context) {

    companion object {
        private val CARD_NUMBER = stringPreferencesKey("card_number")
        private val NAME_ON_CARD = stringPreferencesKey("name_on_card")
        private val EXPIRY_DATE = stringPreferencesKey("expiry_date")
        private val SECURITY_CODE = stringPreferencesKey("security_code")
    }

    suspend fun savePaymentInfo(
        cardNumber: String,
        nameOnCard: String,
        expiryDate: String,
        securityCode: String
    ) {
        context.paymentDataStore.edit { prefs ->
            prefs[CARD_NUMBER] = cardNumber
            prefs[NAME_ON_CARD] = nameOnCard
            prefs[EXPIRY_DATE] = expiryDate
            prefs[SECURITY_CODE] = securityCode
        }
    }

    fun getPaymentInfo(): Flow<Map<String, String>> = context.paymentDataStore.data.map { prefs ->
        mapOf(
            "cardNumber" to (prefs[CARD_NUMBER] ?: ""),
            "nameOnCard" to (prefs[NAME_ON_CARD] ?: ""),
            "expiryDate" to (prefs[EXPIRY_DATE] ?: ""),
            "securityCode" to (prefs[SECURITY_CODE] ?: "")
        )
    }
}
