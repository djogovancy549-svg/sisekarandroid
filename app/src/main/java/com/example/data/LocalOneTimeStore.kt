package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sisekarDataStore: DataStore<Preferences> by preferencesDataStore(name = "sisekar_patient_prefs")

class LocalOneTimeStore(private val context: Context) {

    private object Keys {
        val USED_PINS = stringSetPreferencesKey("used_pins")
        val LAST_SUBMISSION_ID = stringPreferencesKey("last_submission_id")
        val LAST_PIN = stringPreferencesKey("last_pin")
        val LAST_PATIENT_NAME = stringPreferencesKey("last_patient_name")
        val LAST_SERVICE_UNIT = stringPreferencesKey("last_service_unit")
        val LAST_DATE_STR = stringPreferencesKey("last_date_str")
        val LAST_TIME_STR = stringPreferencesKey("last_time_str")
        val LAST_AVG_SCORE = doublePreferencesKey("last_avg_score")
        val LAST_IKM_SCORE = doublePreferencesKey("last_ikm_score")
        val LAST_MUTU = stringPreferencesKey("last_mutu")
    }

    val lastReceiptFlow: Flow<CompletedReceipt?> = context.sisekarDataStore.data.map { prefs ->
        val subId = prefs[Keys.LAST_SUBMISSION_ID] ?: return@map null
        CompletedReceipt(
            submissionId = subId,
            pin = prefs[Keys.LAST_PIN].orEmpty(),
            patientName = prefs[Keys.LAST_PATIENT_NAME].orEmpty(),
            serviceUnit = prefs[Keys.LAST_SERVICE_UNIT].orEmpty(),
            dateStr = prefs[Keys.LAST_DATE_STR].orEmpty(),
            timeStr = prefs[Keys.LAST_TIME_STR].orEmpty(),
            averageScore = prefs[Keys.LAST_AVG_SCORE] ?: 0.0,
            ikmScore = prefs[Keys.LAST_IKM_SCORE] ?: 0.0,
            mutuLayanan = prefs[Keys.LAST_MUTU].orEmpty()
        )
    }

    suspend fun isPinUsedLocally(cleanPin: String): Boolean {
        val used = context.sisekarDataStore.data.first()[Keys.USED_PINS].orEmpty()
        return used.contains(cleanPin)
    }

    suspend fun markPinUsedAndSaveReceipt(receipt: CompletedReceipt) {
        context.sisekarDataStore.edit { prefs ->
            val currentUsed = prefs[Keys.USED_PINS].orEmpty().toMutableSet()
            if (receipt.pin.isNotBlank()) {
                currentUsed.add(receipt.pin)
            }
            prefs[Keys.USED_PINS] = currentUsed
            prefs[Keys.LAST_SUBMISSION_ID] = receipt.submissionId
            prefs[Keys.LAST_PIN] = receipt.pin
            prefs[Keys.LAST_PATIENT_NAME] = receipt.patientName
            prefs[Keys.LAST_SERVICE_UNIT] = receipt.serviceUnit
            prefs[Keys.LAST_DATE_STR] = receipt.dateStr
            prefs[Keys.LAST_TIME_STR] = receipt.timeStr
            prefs[Keys.LAST_AVG_SCORE] = receipt.averageScore
            prefs[Keys.LAST_IKM_SCORE] = receipt.ikmScore
            prefs[Keys.LAST_MUTU] = receipt.mutuLayanan
        }
    }

    suspend fun markPinUsedOnly(cleanPin: String) {
        if (cleanPin.isBlank()) return
        context.sisekarDataStore.edit { prefs ->
            val currentUsed = prefs[Keys.USED_PINS].orEmpty().toMutableSet()
            currentUsed.add(cleanPin)
            prefs[Keys.USED_PINS] = currentUsed
        }
    }

    suspend fun clearActiveReceiptForNewPatient() {
        context.sisekarDataStore.edit { prefs ->
            prefs.remove(Keys.LAST_SUBMISSION_ID)
            prefs.remove(Keys.LAST_PIN)
            prefs.remove(Keys.LAST_PATIENT_NAME)
            prefs.remove(Keys.LAST_SERVICE_UNIT)
            prefs.remove(Keys.LAST_DATE_STR)
            prefs.remove(Keys.LAST_TIME_STR)
            prefs.remove(Keys.LAST_AVG_SCORE)
            prefs.remove(Keys.LAST_IKM_SCORE)
            prefs.remove(Keys.LAST_MUTU)
        }
    }
}
