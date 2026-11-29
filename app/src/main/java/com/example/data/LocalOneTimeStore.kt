package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sisekarDataStore: DataStore<Preferences> by preferencesDataStore(name = "sisekar_patient_prefs")

class LocalOneTimeStore(private val context: Context) {

    private object Keys {
        val USED_PIN_HASHES = stringSetPreferencesKey("used_pin_hashes")
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val LOCKOUT_UNTIL_MS = longPreferencesKey("lockout_until_ms")
        val LAST_SUBMISSION_ID = stringPreferencesKey("last_submission_id")
        val LAST_PIN = stringPreferencesKey("last_pin")
        val LAST_PATIENT_NAME = stringPreferencesKey("last_patient_name")
        val LAST_ROOM = stringPreferencesKey("last_room")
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
            room = prefs[Keys.LAST_ROOM].orEmpty(),
            serviceUnit = prefs[Keys.LAST_SERVICE_UNIT].orEmpty(),
            dateStr = prefs[Keys.LAST_DATE_STR].orEmpty(),
            timeStr = prefs[Keys.LAST_TIME_STR].orEmpty(),
            averageScore = prefs[Keys.LAST_AVG_SCORE] ?: 0.0,
            ikmScore = prefs[Keys.LAST_IKM_SCORE] ?: 0.0,
            mutuLayanan = prefs[Keys.LAST_MUTU].orEmpty()
        )
    }

    suspend fun isPinUsedLocally(cleanPin: String): Boolean {
        val hashed = SecurityUtils.sha256Pin(cleanPin)
        val used = context.sisekarDataStore.data.first()[Keys.USED_PIN_HASHES].orEmpty()
        return used.contains(hashed)
    }

    suspend fun getRemainingLockoutSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val until = context.sisekarDataStore.data.first()[Keys.LOCKOUT_UNTIL_MS] ?: 0L
        if (until <= nowMs) return 0L
        return ((until - nowMs) + 999L) / 1000L
    }

    suspend fun recordFailedPinAttempt(nowMs: Long = System.currentTimeMillis()): Long {
        var lockoutSeconds = 0L
        context.sisekarDataStore.edit { prefs ->
            val attempts = (prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0) + 1
            prefs[Keys.FAILED_PIN_ATTEMPTS] = attempts
            lockoutSeconds = when {
                attempts >= 8 -> 300L
                attempts >= 5 -> 60L
                else -> 0L
            }
            if (lockoutSeconds > 0L) {
                prefs[Keys.LOCKOUT_UNTIL_MS] = nowMs + (lockoutSeconds * 1000L)
            }
        }
        return lockoutSeconds
    }

    suspend fun resetPinRateLimit() {
        context.sisekarDataStore.edit { prefs ->
            prefs.remove(Keys.FAILED_PIN_ATTEMPTS)
            prefs.remove(Keys.LOCKOUT_UNTIL_MS)
        }
    }

    suspend fun markPinUsedAndSaveReceipt(
        receipt: CompletedReceipt,
        rawPinForHash: String = receipt.pin
    ) {
        val cleanPin = rawPinForHash.filter { it.isDigit() }
        val maskedPin = SecurityUtils.maskPin(cleanPin)
        context.sisekarDataStore.edit { prefs ->
            val currentUsed = prefs[Keys.USED_PIN_HASHES].orEmpty().toMutableSet()
            if (cleanPin.isNotBlank()) {
                currentUsed.add(SecurityUtils.sha256Pin(cleanPin))
            }
            prefs[Keys.USED_PIN_HASHES] = currentUsed
            prefs[Keys.LAST_SUBMISSION_ID] = receipt.submissionId
            prefs[Keys.LAST_PIN] = maskedPin
            prefs[Keys.LAST_PATIENT_NAME] = receipt.patientName
            prefs[Keys.LAST_ROOM] = receipt.room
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
        val hashed = SecurityUtils.sha256Pin(cleanPin)
        context.sisekarDataStore.edit { prefs ->
            val currentUsed = prefs[Keys.USED_PIN_HASHES].orEmpty().toMutableSet()
            currentUsed.add(hashed)
            prefs[Keys.USED_PIN_HASHES] = currentUsed
        }
    }

    suspend fun clearActiveReceiptForNewPatient() {
        context.sisekarDataStore.edit { prefs ->
            prefs.remove(Keys.LAST_SUBMISSION_ID)
            prefs.remove(Keys.LAST_PIN)
            prefs.remove(Keys.LAST_PATIENT_NAME)
            prefs.remove(Keys.LAST_ROOM)
            prefs.remove(Keys.LAST_SERVICE_UNIT)
            prefs.remove(Keys.LAST_DATE_STR)
            prefs.remove(Keys.LAST_TIME_STR)
            prefs.remove(Keys.LAST_AVG_SCORE)
            prefs.remove(Keys.LAST_IKM_SCORE)
            prefs.remove(Keys.LAST_MUTU)
        }
    }
}
