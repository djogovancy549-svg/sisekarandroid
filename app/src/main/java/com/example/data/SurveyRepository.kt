package com.example.data

import com.squareup.moshi.JsonDataException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.math.roundToInt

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
        val remainingLock = localStore.getRemainingLockoutSeconds()
        if (remainingLock > 0L) {
            return RepoResult.Error(
                "Terlalu banyak percobaan PIN gagal. Silakan tunggu $remainingLock detik sebelum mencoba lagi."
            )
        }

        val cleanPin = rawPin.filter { it.isDigit() }
        if (!Regex("^\\d{4,6}$").matches(cleanPin)) {
            return RepoResult.Error("Format PIN harus 4 hingga 6 digit angka.")
        }

        if (localStore.isPinUsedLocally(cleanPin)) {
            return RepoResult.Error("PIN ini sudah pernah digunakan pada perangkat ini (hanya berlaku 1 kali pakai).")
        }

        return try {
            val response = api.validatePin(pin = cleanPin)
            if (response.valid) {
                localStore.resetPinRateLimit()
                RepoResult.Success(response.copy(pin = response.pin ?: cleanPin))
            } else {
                if (response.status.equals("used", ignoreCase = true)) {
                    localStore.markPinUsedOnly(cleanPin)
                }
                val lockoutSec = localStore.recordFailedPinAttempt()
                val baseMsg = when (response.status.lowercase()) {
                    "used" -> "PIN ini sudah NON-AKTIF karena telah digunakan sebelumnya."
                    "not_found" -> "PIN tidak terdaftar di sistem RSUD Aeramo. Periksa kembali angka PIN Anda."
                    "invalid" -> "Format PIN tidak valid (minimal 4–6 digit angka)."
                    else -> "PIN tidak dapat digunakan."
                }
                val finalMsg = if (lockoutSec > 0L) {
                    "$baseMsg Percobaan dibatasi sementara ($lockoutSec detik)."
                } else {
                    response.message?.takeIf { it.isNotBlank() } ?: baseMsg
                }
                RepoResult.Error(finalMsg)
            }
        } catch (e: Exception) {
            RepoResult.Error(mapExceptionToIndonesian(e))
        }
    }

    suspend fun submitSurvey(
        request: SurveySubmissionRequest,
        receipt: CompletedReceipt
    ): RepoResult<SurveySubmissionResponse> {
        val cleanPin = request.pin.filter { it.isDigit() }
        if (!Regex("^\\d{4,6}$").matches(cleanPin)) {
            return RepoResult.Error("PIN tidak valid untuk pengiriman survei.")
        }
        if (localStore.isPinUsedLocally(cleanPin)) {
            return RepoResult.Error("PIN ini sudah pernah dikirim sebelumnya dan tidak dapat digunakan ulang.")
        }

        val scores = listOf(
            request.q1, request.q2, request.q3, request.q4, request.q5,
            request.q6, request.q7, request.q8, request.q9
        )
        if (scores.any { it !in 1..4 }) {
            return RepoResult.Error("Seluruh 9 aspek penilaian harus bernilai antara 1 sampai 4.")
        }

        val safeAvg = ((scores.sum().toDouble() / scores.size) * 100.0).roundToInt() / 100.0
        val safeIkm = (((safeAvg / 4.0) * 100.0) * 100.0).roundToInt() / 100.0
        val safeMutu = SurveyCatalog.computeIkmMutu(safeIkm)

        val safeGender = request.jenisKelamin.takeIf { it in SurveyCatalog.genders } ?: "Laki-laki"
        val safeEducation = request.pendidikan.takeIf { it in SurveyCatalog.educationLevels } ?: "SMA / SMK"
        val safeOccupation = request.pekerjaan.takeIf { it in SurveyCatalog.occupations } ?: "Lainnya"
        val safeService = request.jenisLayanan.takeIf { it in SurveyCatalog.serviceUnits }
            ?: SecurityUtils.sanitizeForSheet(request.jenisLayanan, 60, "Rawat Inap")

        val ageInt = request.usia.filter { it.isDigit() }.toIntOrNull()
        val safeAge = if (ageInt != null && ageInt in 1..120) ageInt.toString() else "-"

        val safeRequest = request.copy(
            patientPin = cleanPin,
            pin = cleanPin,
            namaPasien = SecurityUtils.sanitizeForSheet(request.namaPasien, 80, "(Anonim)"),
            jenisKelamin = safeGender,
            pendidikan = safeEducation,
            usia = safeAge,
            pekerjaan = safeOccupation,
            jenisLayanan = safeService,
            averageScore = safeAvg,
            ikmScore = safeIkm,
            mutuLayanan = safeMutu,
            saran = SecurityUtils.sanitizeForSheet(request.saran, 500, "-")
        )

        val safeReceipt = receipt.copy(
            pin = SecurityUtils.maskPin(cleanPin),
            patientName = safeRequest.namaPasien,
            serviceUnit = safeService,
            averageScore = safeAvg,
            ikmScore = safeIkm,
            mutuLayanan = safeMutu
        )

        return try {
            val response = api.submitSurvey(safeRequest)
            val isSuccess = response.status.equals("success", ignoreCase = true) || response.success == true
            if (isSuccess) {
                localStore.markPinUsedAndSaveReceipt(
                    safeReceipt.copy(submissionId = response.surveyId ?: safeReceipt.submissionId),
                    rawPinForHash = cleanPin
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
            is IOException -> "Tidak dapat terhubung ke server secara aman. Periksa koneksi internet Anda."
            is HttpException -> "Server sedang sibuk (Kode ${e.code()}). Silakan coba sesaat lagi."
            is JsonDataException -> "Format respon server tidak dikenali. Silakan coba lagi."
            else -> "Terjadi kesalahan jaringan. Silakan coba lagi."
        }
    }
}
