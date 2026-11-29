package com.example.data

import com.squareup.moshi.JsonDataException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>
    data class Error(val message: String) : RepoResult<Nothing>
}

class SurveyRepository(
    private val api: SisekarApiService,
    private val localStore: LocalOneTimeStore
) {
    val lastReceiptFlow: Flow<CompletedReceipt?> = localStore.lastReceiptFlow

    suspend fun checkServerOnline(): Boolean {
        return try {
            val res = api.ping()
            res.success == true || res.status.equals("online", ignoreCase = true)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun validatePin(rawPin: String): RepoResult<PinValidationResponse> {
        val cleanPin = rawPin.filter { it.isDigit() }
        if (cleanPin.length < 4) {
            return RepoResult.Error("Masukkan minimal 4 hingga 6 digit PIN pasien.")
        }

        if (localStore.isPinUsedLocally(cleanPin)) {
            return RepoResult.Error("PIN $cleanPin sudah pernah digunakan pada perangkat ini (hanya berlaku 1 kali pakai).")
        }

        return try {
            val response = api.validatePin(pin = cleanPin)
            if (response.valid) {
                RepoResult.Success(response.copy(pin = response.pin ?: cleanPin))
            } else {
                if (response.status.equals("used", ignoreCase = true)) {
                    localStore.markPinUsedOnly(cleanPin)
                }
                val fallbackMsg = when (response.status.lowercase()) {
                    "used" -> "PIN ini sudah NON-AKTIF karena telah digunakan sebelumnya."
                    "not_found" -> "PIN tidak terdaftar di sistem RSUD Aeramo. Periksa kembali angka PIN Anda."
                    "invalid" -> "Format PIN tidak valid (minimal 4–6 digit angka)."
                    else -> "PIN tidak dapat digunakan."
                }
                RepoResult.Error(response.message?.takeIf { it.isNotBlank() } ?: fallbackMsg)
            }
        } catch (e: Exception) {
            RepoResult.Error(mapExceptionToIndonesian(e))
        }
    }

    suspend fun submitSurvey(
        request: SurveySubmissionRequest,
        receipt: CompletedReceipt
    ): RepoResult<SurveySubmissionResponse> {
        return try {
            val response = api.submitSurvey(request)
            val isSuccess = response.status.equals("success", ignoreCase = true) || response.success == true
            if (isSuccess) {
                localStore.markPinUsedAndSaveReceipt(
                    receipt.copy(submissionId = response.surveyId ?: receipt.submissionId)
                )
                RepoResult.Success(response)
            } else {
                RepoResult.Error(
                    response.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal menyimpan survei ke server RSUD Aeramo."
                )
            }
        } catch (e: Exception) {
            RepoResult.Error(mapExceptionToIndonesian(e))
        }
    }

    suspend fun resetForNewPatientPin() {
        localStore.clearActiveReceiptForNewPatient()
    }

    private fun mapExceptionToIndonesian(e: Exception): String {
        return when (e) {
            is SocketTimeoutException -> "Waktu koneksi ke server habis. Silakan coba lagi."
            is IOException -> "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
            is HttpException -> "Server sedang sibuk (Kode ${e.code()}). Silakan coba sesaat lagi."
            is JsonDataException -> "Format respon server tidak dikenali. Silakan coba lagi."
            else -> e.localizedMessage ?: "Terjadi kesalahan jaringan. Silakan coba lagi."
        }
    }
}
