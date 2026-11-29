package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnsweredDetailItem
import com.example.data.CompletedReceipt
import com.example.data.LocalOneTimeStore
import com.example.data.PinValidationResponse
import com.example.data.RepoResult
import com.example.data.ServiceKey
import com.example.data.SisekarApiService
import com.example.data.SurveyCatalog
import com.example.data.SurveyQuestionItem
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

enum class SurveyStep {
    PIN_VERIFICATION,
    PATIENT_IDENTITY,
    QUESTIONNAIRE,
    FEEDBACK_REVIEW,
    COMPLETED_RECEIPT
}

enum class MainNavTab {
    SURVEY,
    GUIDE
}

enum class QuestionnaireViewMode {
    LIST,
    CARDS
}

enum class ServerStatus {
    CHECKING,
    ONLINE,
    OFFLINE
}

data class SurveyUiState(
    val step: SurveyStep = SurveyStep.PIN_VERIFICATION,
    val activeTab: MainNavTab = MainNavTab.SURVEY,
    val serverStatus: ServerStatus = ServerStatus.CHECKING,

    // Step 1: PIN & Welcome Confirmation
    val pinInput: String = "",
    val isVerifyingPin: Boolean = false,
    val pinError: String? = null,
    val verifiedPinInfo: PinValidationResponse? = null,
    val showPinHelpDialog: Boolean = false,
    val showPinVerifiedDialog: Boolean = false,
    val sessionSubmissionId: String = "",

    // Step 2: Patient Identity (Full Parity with Reference Form)
    val surveyDate: String = defaultWitaDateStr(),
    val surveyShift: String = defaultWitaShiftStr(),
    val patientName: String = "",
    val isAnonymous: Boolean = false,
    val room: String = "",
    val gender: String = "Laki-laki",
    val age: String = "",
    val education: String = "SMA",
    val occupation: String = "LAINNYA",
    val occupationOther: String = "",
    val serviceKey: ServiceKey = ServiceKey.RAWAT_INAP,
    val customServiceName: String = "",
    val identityError: String? = null,

    // Step 2: Dynamic Unit-Specific Questionnaire (Single Scrollable Form by default)
    val questionnaireViewMode: QuestionnaireViewMode = QuestionnaireViewMode.LIST,
    val currentAspectIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),

    // Step 4: Feedback, Submission & Confirmation Modal
    val suggestion: String = "",
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val pendingLockReceipt: CompletedReceipt? = null,

    // Step 5: One-Time Completion Receipt
    val completedReceipt: CompletedReceipt? = null
) {
    val activeQuestions: List<SurveyQuestionItem>
        get() = SurveyCatalog.getQuestionsForService(serviceKey)

    val resolvedServiceUnit: String
        get() = if (serviceKey == ServiceKey.LAINNYA) {
            customServiceName.trim().ifBlank { "Layanan Lainnya" }
        } else {
            SurveyCatalog.getServiceOption(serviceKey).label
        }

    val answeredCount: Int
        get() = activeQuestions.count { answers[it.id] in 1..4 }

    val allAspectsAnswered: Boolean
        get() = activeQuestions.isNotEmpty() && activeQuestions.all { answers[it.id] in 1..4 }

    private val metrics
        get() = SurveyCatalog.computeMetrics(activeQuestions, answers)

    val averageScore: Double
        get() = metrics.averageScore

    val ikmScore: Double
        get() = metrics.ikmScore

    val mutuLayanan: String
        get() = metrics.mutuLayanan

    companion object {
        fun defaultWitaDateStr(): String {
            val tz = TimeZone.getTimeZone("Asia/Makassar")
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(Date())
        }

        fun defaultWitaShiftStr(): String {
            val tz = TimeZone.getTimeZone("Asia/Makassar")
            val hour = SimpleDateFormat("HH", Locale.US).apply { timeZone = tz }.format(Date()).toIntOrNull() ?: 10
            return if (hour < 14) SurveyCatalog.shiftOptions[0] else SurveyCatalog.shiftOptions[1]
        }
    }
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
                        activeTab = MainNavTab.SURVEY,
                        completedReceipt = existingReceipt
                    )
                }
            }
        }
        refreshServerStatus()
    }

    fun selectTab(tab: MainNavTab) {
        if (_uiState.value.step == SurveyStep.COMPLETED_RECEIPT && tab == MainNavTab.GUIDE) return
        _uiState.update { it.copy(activeTab = tab) }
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

    fun setPinHelpVisible(visible: Boolean) {
        _uiState.update { it.copy(showPinHelpDialog = visible) }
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
                    val regRoom = info.room?.trim().orEmpty()
                    val matchedKey = SurveyCatalog.mapServiceTextToKey(info.service)

                    _uiState.update {
                        it.copy(
                            isVerifyingPin = false,
                            pinError = null,
                            verifiedPinInfo = info,
                            showPinVerifiedDialog = true,
                            sessionSubmissionId = generateArmSubmissionId(),
                            patientName = regName,
                            isAnonymous = false,
                            room = regRoom,
                            serviceKey = matchedKey,
                            answers = emptyMap(),
                            currentAspectIndex = 0,
                            serverStatus = ServerStatus.ONLINE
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

    fun confirmPinVerifiedAndStart() {
        _uiState.update {
            it.copy(
                showPinVerifiedDialog = false,
                activeTab = MainNavTab.SURVEY,
                identityError = null,
                submitError = null,
                step = SurveyStep.PATIENT_IDENTITY
            )
        }
    }

    fun dismissPinVerifiedDialog() {
        _uiState.update { it.copy(showPinVerifiedDialog = false) }
    }

    fun onSurveyDateChanged(dateStr: String) {
        _uiState.update { it.copy(surveyDate = dateStr) }
    }

    fun onSurveyShiftSelected(shift: String) {
        _uiState.update { it.copy(surveyShift = shift) }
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

    fun onRoomChanged(room: String) {
        _uiState.update { it.copy(room = room, identityError = null) }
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

    fun onOccupationOtherChanged(other: String) {
        _uiState.update { it.copy(occupationOther = other) }
    }

    fun onServiceKeySelected(key: ServiceKey) {
        _uiState.update {
            if (it.serviceKey == key) it
            else it.copy(
                serviceKey = key,
                answers = emptyMap(),
                currentAspectIndex = 0,
                submitError = null
            )
        }
    }

    fun onCustomServiceNameChanged(name: String) {
        _uiState.update { it.copy(customServiceName = name) }
    }

    fun validateIdentityFields(): Boolean {
        val state = _uiState.value
        val ageNum = state.age.toIntOrNull()
        if (state.age.isNotBlank() && (ageNum == null || ageNum < 1 || ageNum > 120)) {
            _uiState.update { it.copy(identityError = "Usia harus antara 1 sampai 120 tahun.") }
            return false
        }
        _uiState.update { it.copy(identityError = null) }
        return true
    }

    fun setQuestionnaireViewMode(mode: QuestionnaireViewMode) {
        _uiState.update { it.copy(questionnaireViewMode = mode) }
    }

    fun selectAspectIndex(index: Int) {
        val maxIdx = _uiState.value.activeQuestions.lastIndex.coerceAtLeast(0)
        _uiState.update { it.copy(currentAspectIndex = index.coerceIn(0, maxIdx)) }
    }

    fun selectAnswer(questionId: String, score: Int, autoAdvance: Boolean = false) {
        _uiState.update { state ->
            val updated = state.answers.toMutableMap().apply { put(questionId, score) }
            val maxIdx = state.activeQuestions.lastIndex.coerceAtLeast(0)
            val nextIdx = if (autoAdvance && state.currentAspectIndex < maxIdx) {
                state.currentAspectIndex + 1
            } else {
                state.currentAspectIndex
            }
            state.copy(
                answers = updated,
                currentAspectIndex = nextIdx,
                submitError = null
            )
        }
    }

    fun goToNextAspectInFocusMode() {
        val state = _uiState.value
        val questions = state.activeQuestions
        if (state.currentAspectIndex < questions.lastIndex) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex + 1) }
        } else {
            val firstUnanswered = questions.indexOfFirst { state.answers[it.id] == null }
            if (firstUnanswered >= 0) {
                _uiState.update { it.copy(currentAspectIndex = firstUnanswered) }
            }
        }
    }

    fun goToPreviousAspectInFocusMode() {
        val state = _uiState.value
        if (state.currentAspectIndex > 0) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex - 1) }
        }
    }

    fun resetSurveyFormFields() {
        _uiState.update {
            it.copy(
                answers = emptyMap(),
                suggestion = "",
                currentAspectIndex = 0,
                identityError = null,
                submitError = null
            )
        }
    }

    fun onSuggestionChanged(text: String) {
        _uiState.update { it.copy(suggestion = text.take(600)) }
    }

    fun proceedFromIdentityToQuestionnaire() {
        if (validateIdentityFields()) {
            _uiState.update { it.copy(step = SurveyStep.QUESTIONNAIRE, identityError = null) }
        }
    }

    fun goToPreviousAspectOrIdentity() {
        val state = _uiState.value
        if (state.questionnaireViewMode == QuestionnaireViewMode.CARDS && state.currentAspectIndex > 0) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex - 1) }
        } else {
            _uiState.update { it.copy(step = SurveyStep.PATIENT_IDENTITY) }
        }
    }

    fun goToNextAspectOrReview() {
        val state = _uiState.value
        val questions = state.activeQuestions
        if (state.questionnaireViewMode == QuestionnaireViewMode.CARDS && state.currentAspectIndex < questions.lastIndex) {
            _uiState.update { it.copy(currentAspectIndex = it.currentAspectIndex + 1) }
        } else {
            if (state.allAspectsAnswered) {
                _uiState.update { it.copy(step = SurveyStep.FEEDBACK_REVIEW, submitError = null) }
            } else {
                val firstUnanswered = questions.indexOfFirst { state.answers[it.id] == null }
                if (firstUnanswered >= 0) {
                    _uiState.update {
                        it.copy(
                            questionnaireViewMode = QuestionnaireViewMode.CARDS,
                            currentAspectIndex = firstUnanswered
                        )
                    }
                }
            }
        }
    }

    fun editAspectFromReview(index: Int) {
        val maxIdx = _uiState.value.activeQuestions.lastIndex.coerceAtLeast(0)
        _uiState.update {
            it.copy(
                step = SurveyStep.QUESTIONNAIRE,
                questionnaireViewMode = QuestionnaireViewMode.CARDS,
                currentAspectIndex = index.coerceIn(0, maxIdx)
            )
        }
    }

    fun navigateBack() {
        val current = _uiState.value
        when (current.step) {
            SurveyStep.PATIENT_IDENTITY -> _uiState.update {
                it.copy(step = SurveyStep.PIN_VERIFICATION, pinError = null, submitError = null)
            }
            SurveyStep.QUESTIONNAIRE -> _uiState.update {
                it.copy(step = SurveyStep.PATIENT_IDENTITY, identityError = null)
            }
            SurveyStep.FEEDBACK_REVIEW -> _uiState.update {
                it.copy(step = SurveyStep.QUESTIONNAIRE, submitError = null)
            }
            SurveyStep.PIN_VERIFICATION, SurveyStep.COMPLETED_RECEIPT -> Unit
        }
    }

    fun submitSurvey() {
        val state = _uiState.value
        if (!state.allAspectsAnswered || state.isSubmitting) return

        val questions = state.activeQuestions
        val computed = SurveyCatalog.computeMetrics(questions, state.answers)
        val pointMap = computed.pointAverages

        val answeredDetails = questions.mapIndexed { idx, q ->
            val score = state.answers[q.id] ?: 0
            val optLabel = q.options.firstOrNull { it.value == score }?.label ?: "Nilai $score"
            AnsweredDetailItem(
                qIndex = idx + 1,
                id = q.id,
                aspek = q.aspek,
                uraian = q.uraian,
                score = score,
                label = optLabel
            )
        }

        val finalPatientName = if (state.isAnonymous || state.patientName.isBlank()) {
            "(Anonim)"
        } else {
            state.patientName.trim()
        }
        val cleanPin = state.verifiedPinInfo?.pin?.ifBlank { state.pinInput } ?: state.pinInput
        val subId = state.sessionSubmissionId.ifBlank { generateArmSubmissionId() }
        val dateStr = state.surveyDate.ifBlank { SurveyUiState.defaultWitaDateStr() }
        val shiftStr = state.surveyShift.ifBlank { SurveyUiState.defaultWitaShiftStr() }
        val serviceLabel = state.resolvedServiceUnit

        val request = SurveySubmissionRequest(
            id = subId,
            submissionId = subId,
            patientPin = cleanPin,
            pin = cleanPin,
            tanggalSurvei = dateStr,
            jamSurvei = shiftStr,
            namaPasien = finalPatientName,
            ruangan = state.room.trim(),
            jenisKelamin = state.gender,
            pendidikan = state.education,
            usia = state.age.ifBlank { "-" },
            pekerjaan = state.occupation,
            pekerjaanLainnya = if (state.occupation == "LAINNYA") state.occupationOther.trim() else null,
            jenisLayanan = serviceLabel,
            answeredDetails = answeredDetails,
            q1 = pointMap["q1"] ?: 0.0,
            q2 = pointMap["q2"] ?: 0.0,
            q3 = pointMap["q3"] ?: 0.0,
            q4 = pointMap["q4"] ?: 0.0,
            q5 = pointMap["q5"] ?: 0.0,
            q6 = pointMap["q6"] ?: 0.0,
            q7 = pointMap["q7"] ?: 0.0,
            q8 = pointMap["q8"] ?: 0.0,
            q9 = pointMap["q9"] ?: 0.0,
            averageScore = computed.averageScore,
            ikmScore = computed.ikmScore,
            mutuLayanan = computed.mutuLayanan,
            saran = state.suggestion.trim().ifBlank { "-" }
        )

        val receipt = CompletedReceipt(
            submissionId = subId,
            pin = cleanPin,
            patientName = finalPatientName,
            room = state.room.trim(),
            serviceUnit = serviceLabel,
            dateStr = dateStr,
            timeStr = shiftStr,
            averageScore = computed.averageScore,
            ikmScore = computed.ikmScore,
            mutuLayanan = computed.mutuLayanan
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            when (val result = repository.submitSurvey(request, receipt)) {
                is RepoResult.Success -> {
                    val savedId = result.data.surveyId?.takeIf { it.isNotBlank() } ?: subId
                    val savedReceipt = receipt.copy(submissionId = savedId)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = null,
                            pendingLockReceipt = savedReceipt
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

    fun confirmFinishAndLock() {
        val lockedReceipt = _uiState.value.pendingLockReceipt ?: return
        _uiState.update {
            it.copy(
                pendingLockReceipt = null,
                completedReceipt = lockedReceipt,
                activeTab = MainNavTab.SURVEY,
                step = SurveyStep.COMPLETED_RECEIPT
            )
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
