package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompletedReceipt
import com.example.data.LocalOneTimeStore
import com.example.data.PinValidationResponse
import com.example.data.RepoResult
import com.example.data.SisekarApiService
import com.example.data.SurveyCatalog
import com.example.data.SurveyRepository
import com.example.data.SurveySubmissionRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class SurveyStep {
    PIN_VERIFICATION,
    PATIENT_IDENTITY,
    QUESTIONNAIRE,
    FEEDBACK_REVIEW,
    COMPLETED_RECEIPT
}

enum class ServerStatus {
    CHECKING,
    ONLINE,
    OFFLINE
}

data class SurveyUiState(
    val step: SurveyStep = SurveyStep.PIN_VERIFICATION,
    val serverStatus: ServerStatus = ServerStatus.CHECKING,

    // Step 1: PIN
    val pinInput: String = "",
    val isVerifyingPin: Boolean = false,
    val pinError: String? = null,
    val verifiedPinInfo: PinValidationResponse? = null,
    val sessionSubmissionId: String = "",

    // Step 2: Patient Identity
    val patientName: String = "",
    val isAnonymous: Boolean = false,
    val gender: String = "Laki-laki",
    val age: String = "",
    val education: String = "SMA",
    val occupation: String = "LAINNYA",
    val serviceUnit: String = "Rawat Inap",
    val identityError: String? = null,

    // Step 3: 9-Aspect Questionnaire
    val currentAspectIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),

    // Step 4: Feedback & Submission
    val suggestion: String = "",
    val isSubmitting: Boolean = false,
    val submitError: String? = null,

    // Step 5: One-Time Completion Receipt
    val completedReceipt: CompletedReceipt? = null
) {
    val answeredCount: Int
        get() = answers.size

    val allAspectsAnswered: Boolean
        get() = SurveyCatalog.aspects.all { answers[it.id] in 1..4 }

    val averageScore: Double
        get() {
            val valid = answers.values.filter { it in 1..4 }
            if (valid.isEmpty()) return 0.0
            val raw = valid.sum().toDouble() / valid.size
            return (raw * 100.0).roundToInt() / 100.0
        }

    val ikmScore: Double
        get() {
            val avg = averageScore
            if (avg <= 0.0) return 0.0
            val raw = (avg / 4.0) * 100.0
            return (raw * 100.0).roundToInt() / 100.0
        }

    val mutuLayanan: String
        get() = SurveyCatalog.computeIkmMutu(ikmScore)
}

class SurveyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SurveyRepository(
        api = SisekarApiService.create(),
        localStore = LocalOneTimeStore(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(SurveyUiState())
    val uiState: StateFlow<SurveyUiState> = _uiState.asStateFlow()

    init {
        checkInitialReceiptAndServer()
    }

    private fun checkInitialReceiptAndServer() {
        viewModelScope.launch {
            val existingReceipt = repository.lastReceiptFlow.first()
            if (existingReceipt != null) {
                _uiState.update {
                    it.copy(
                        step = SurveyStep.COMPLETED_RECEIPT,
                        completedReceipt = existingReceipt
                    )
                }
            }
        }
        refreshServerStatus()
    }

    fun refreshServerStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(serverStatus = ServerStatus.CHECKING) }
            val online = repository.checkServerOnline()
            _uiState.update {
                it.copy(serverStatus = if (online) ServerStatus.ONLINE else ServerStatus.OFFLINE)
            }
        }
    }

    fun onPinChanged(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(pinInput = digitsOnly, pinError = null) }
    }

    fun verifyPin() {
        val currentPin = _uiState.value.pinInput
        if (currentPin.length < 4) {
            _uiState.update { it.copy(pinError = "Masukkan 4–6 digit angka PIN pasien.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingPin = true, pinError = null) }
            when (val result = repository.validatePin(currentPin)) {
                is RepoResult.Success -> {
                    val info = result.data
                    val regName = info.patientName?.trim().orEmpty()
                    val regService = info.service?.trim().orEmpty()
                    val matchedService = SurveyCatalog.serviceUnits.firstOrNull {
                        it.equals(regService, ignoreCase = true) ||
                            it.contains(regService, ignoreCase = true) ||
                            regService.contains(it, ignoreCase = true)
                    } ?: regService.ifBlank { "Rawat Inap" }

                    _uiState.update {
                        it.copy(
                            isVerifyingPin = false,
                            pinError = null,
                            verifiedPinInfo = info,
                            sessionSubmissionId = generateArmSubmissionId(),
                            patientName = regName,
                            isAnonymous = false,
                            serviceUnit = matchedService,
                            serverStatus = ServerStatus.ONLINE,
                            step = SurveyStep.PATIENT_IDENTITY
                        )
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingPin = false,
                            pinError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onPatientNameChanged(name: String) {
        _uiState.update { it.copy(patientName = name, identityError = null) }
    }

    fun onAnonymousToggled(anonymous: Boolean) {
        _uiState.update {
            it.copy(
                isAnonymous = anonymous,
                patientName = if (anonymous) "" else it.patientName,
                identityError = null
            )
        }
    }

    fun onGenderSelected(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun onAgeChanged(age: String) {
        val digits = age.filter { it.isDigit() }.take(3)
        _uiState.update { it.copy(age = digits, identityError = null) }
    }

    fun onEducationSelected(education: String) {
        _uiState.update { it.copy(education = education) }
    }

    fun onOccupationSelected(occupation: String) {
        _uiState.update { it.copy(occupation = occupation) }
    }

    fun onServiceUnitSelected(service: String) {
        _uiState.update { it.copy(serviceUnit = service) }
    }

    fun proceedFromIdentityToQuestionnaire() {
        val state = _uiState.value
        val ageNum = state.age.toIntOrNull()
        if (state.age.isNotBlank() && (ageNum == null || ageNum < 1 || ageNum > 120)) {
            _uiState.update { it.copy(identityError = "Usia harus antara 1 sampai 120 tahun.") }
            return
        }
        _uiState.update {
            it.copy(
                identityError = null,
                step = SurveyStep.QUESTIONNAIRE
            )
        }
    }

    fun selectAspectIndex(index: Int) {
        val clamped = index.coerceIn(0, SurveyCatalog.aspects.lastIndex)
        _uiState.update { it.copy(currentAspectIndex = clamped) }
    }

    fun selectAnswer(aspectId: String, score: Int, autoAdvance: Boolean = false) {
        _uiState.update { state ->
            val updated = state.answers.toMutableMap().apply { put(aspectId, score) }
            val nextIdx = if (autoAdvance && state.currentAspectIndex < SurveyCatalog.aspects.lastIndex) {
                state.currentAspectIndex + 1
            } else {
                state.currentAspectIndex
            }
            state.copy(answers = updated, currentAspectIndex = nextIdx)
        }
    }

    fun goToNextAspectOrReview() {
        val state = _uiState.value
        if (state.currentAspectIndex < SurveyCatalog.aspects.lastIndex) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex + 1) }
        } else if (state.allAspectsAnswered) {
            _uiState.update { it.copy(step = SurveyStep.FEEDBACK_REVIEW, submitError = null) }
        } else {
            val firstUnanswered = SurveyCatalog.aspects.indexOfFirst { state.answers[it.id] == null }
            if (firstUnanswered >= 0) {
                _uiState.update { it.copy(currentAspectIndex = firstUnanswered) }
            }
        }
    }

    fun goToPreviousAspectOrIdentity() {
        val state = _uiState.value
        if (state.currentAspectIndex > 0) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex - 1) }
        } else {
            _uiState.update { it.copy(step = SurveyStep.PATIENT_IDENTITY) }
        }
    }

    fun editAspectFromReview(aspectIndex: Int) {
        _uiState.update {
            it.copy(
                currentAspectIndex = aspectIndex.coerceIn(0, SurveyCatalog.aspects.lastIndex),
                step = SurveyStep.QUESTIONNAIRE
            )
        }
    }

    fun onSuggestionChanged(text: String) {
        _uiState.update { it.copy(suggestion = text.take(600)) }
    }

    fun navigateBack() {
        val current = _uiState.value
        when (current.step) {
            SurveyStep.PATIENT_IDENTITY -> _uiState.update {
                it.copy(step = SurveyStep.PIN_VERIFICATION, pinError = null)
            }
            SurveyStep.QUESTIONNAIRE -> goToPreviousAspectOrIdentity()
            SurveyStep.FEEDBACK_REVIEW -> _uiState.update {
                it.copy(
                    step = SurveyStep.QUESTIONNAIRE,
                    currentAspectIndex = SurveyCatalog.aspects.lastIndex,
                    submitError = null
                )
            }
            SurveyStep.PIN_VERIFICATION, SurveyStep.COMPLETED_RECEIPT -> Unit
        }
    }

    fun submitSurvey() {
        val state = _uiState.value
        if (!state.allAspectsAnswered || state.isSubmitting) return

        val tz = TimeZone.getTimeZone("Asia/Makassar")
        val now = Date()
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(now)
        val hourWita = SimpleDateFormat("HH", Locale.US).apply { timeZone = tz }.format(now).toIntOrNull() ?: 10
        val shiftStr = when (hourWita) {
            in 8..13 -> "08.00 – 14.00 WITA"
            in 14..19 -> "14.00 – 20.00 WITA"
            else -> "20.00 – 08.00 WITA"
        }

        val finalPatientName = if (state.isAnonymous || state.patientName.isBlank()) {
            "(Anonim)"
        } else {
            state.patientName.trim()
        }
        val cleanPin = state.verifiedPinInfo?.pin?.ifBlank { state.pinInput } ?: state.pinInput
        val subId = state.sessionSubmissionId.ifBlank { generateArmSubmissionId() }
        val avg = state.averageScore
        val ikm = state.ikmScore
        val mutu = state.mutuLayanan

        val request = SurveySubmissionRequest(
            id = subId,
            submissionId = subId,
            patientPin = cleanPin,
            pin = cleanPin,
            tanggalSurvei = dateStr,
            jamSurvei = shiftStr,
            namaPasien = finalPatientName,
            jenisKelamin = state.gender,
            pendidikan = state.education,
            usia = state.age.ifBlank { "-" },
            pekerjaan = state.occupation,
            jenisLayanan = state.serviceUnit,
            q1 = state.answers["q1"] ?: 0,
            q2 = state.answers["q2"] ?: 0,
            q3 = state.answers["q3"] ?: 0,
            q4 = state.answers["q4"] ?: 0,
            q5 = state.answers["q5"] ?: 0,
            q6 = state.answers["q6"] ?: 0,
            q7 = state.answers["q7"] ?: 0,
            q8 = state.answers["q8"] ?: 0,
            q9 = state.answers["q9"] ?: 0,
            averageScore = avg,
            ikmScore = ikm,
            mutuLayanan = mutu,
            saran = state.suggestion.trim().ifBlank { "-" }
        )

        val receipt = CompletedReceipt(
            submissionId = subId,
            pin = cleanPin,
            patientName = finalPatientName,
            serviceUnit = state.serviceUnit,
            dateStr = dateStr,
            timeStr = shiftStr,
            averageScore = avg,
            ikmScore = ikm,
            mutuLayanan = mutu
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            when (val result = repository.submitSurvey(request, receipt)) {
                is RepoResult.Success -> {
                    val savedId = result.data.surveyId?.takeIf { it.isNotBlank() } ?: subId
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = null,
                            completedReceipt = receipt.copy(submissionId = savedId),
                            step = SurveyStep.COMPLETED_RECEIPT
                        )
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = result.message
                        )
                    }
                }
            }
        }
    }

    fun startNewPinSession() {
        viewModelScope.launch {
            repository.resetForNewPatientPin()
            _uiState.value = SurveyUiState(serverStatus = _uiState.value.serverStatus)
            refreshServerStatus()
        }
    }

    private fun generateArmSubmissionId(): String {
        val random = java.security.SecureRandom()
        val sixDigits = (100000 + random.nextInt(900000)).toString()
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val suffix = buildString {
            repeat(3) { append(chars[random.nextInt(chars.length)]) }
        }
        return "ARM-$sixDigits-$suffix"
    }
}
