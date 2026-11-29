package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainNavTab
import com.example.ui.SurveyStep
import com.example.ui.SurveyViewModel
import com.example.ui.components.RoseWatermarkContainer
import com.example.ui.components.SisekarTopHeader
import com.example.ui.screens.CompletedReceiptScreen
import com.example.ui.screens.FeedbackReviewScreen
import com.example.ui.screens.PatientGuideScreen
import com.example.ui.screens.PatientIdentityScreen
import com.example.ui.screens.PinVerificationScreen
import com.example.ui.screens.QuestionnaireScreen
import com.example.ui.theme.SisekarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BuildConfig.DEBUG) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        enableEdgeToEdge()
        setContent {
            SisekarTheme {
                SisekarPatientApp()
            }
        }
    }
}

@Composable
fun SisekarPatientApp(
    viewModel: SurveyViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isLocked = state.step == SurveyStep.COMPLETED_RECEIPT

    if (state.activeTab == MainNavTab.GUIDE) {
        BackHandler {
            viewModel.selectTab(MainNavTab.SURVEY)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        RoseWatermarkContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SisekarTopHeader(
                    serverStatus = state.serverStatus,
                    activeTab = state.activeTab,
                    isDeviceLocked = isLocked,
                    onSelectTab = viewModel::selectTab,
                    onRefreshServer = viewModel::refreshServerStatus
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (state.activeTab == MainNavTab.GUIDE && !isLocked) {
                        PatientGuideScreen(
                            onStartSurvey = { viewModel.selectTab(MainNavTab.SURVEY) }
                        )
                    } else {
                        AnimatedContent(
                            targetState = state.step,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "surveyStepTransition"
                        ) { step ->
                            when (step) {
                                SurveyStep.PIN_VERIFICATION -> {
                                    PinVerificationScreen(
                                        state = state,
                                        onPinChange = viewModel::onPinChanged,
                                        onVerifyClick = viewModel::verifyPin,
                                        onOpenHelp = { viewModel.setPinHelpVisible(true) },
                                        onDismissHelp = { viewModel.setPinHelpVisible(false) },
                                        onConfirmStartAfterPin = viewModel::confirmPinVerifiedAndStart,
                                        onDismissPinDialog = viewModel::dismissPinVerifiedDialog
                                    )
                                }
                                SurveyStep.PATIENT_IDENTITY -> {
                                    PatientIdentityScreen(
                                        state = state,
                                        onBack = viewModel::navigateBack,
                                        onDateChange = viewModel::onSurveyDateChanged,
                                        onShiftSelect = viewModel::onSurveyShiftSelected,
                                        onNameChange = viewModel::onPatientNameChanged,
                                        onAnonymousToggle = viewModel::onAnonymousToggled,
                                        onRoomChange = viewModel::onRoomChanged,
                                        onGenderSelect = viewModel::onGenderSelected,
                                        onAgeChange = viewModel::onAgeChanged,
                                        onEducationSelect = viewModel::onEducationSelected,
                                        onOccupationSelect = viewModel::onOccupationSelected,
                                        onOccupationOtherChange = viewModel::onOccupationOtherChanged,
                                        onServiceKeySelect = viewModel::onServiceKeySelected,
                                        onCustomServiceNameChange = viewModel::onCustomServiceNameChanged,
                                        onNextClick = viewModel::proceedFromIdentityToQuestionnaire
                                    )
                                }
                                SurveyStep.QUESTIONNAIRE -> {
                                    QuestionnaireScreen(
                                        state = state,
                                        onViewModeChange = viewModel::setQuestionnaireViewMode,
                                        onSelectAspect = viewModel::selectAspectIndex,
                                        onSelectScore = { qId, score ->
                                            viewModel.selectAnswer(qId, score, autoAdvance = false)
                                        },
                                        onPrevious = viewModel::goToPreviousAspectOrIdentity,
                                        onNextOrReview = viewModel::goToNextAspectOrReview
                                    )
                                }
                                SurveyStep.FEEDBACK_REVIEW -> {
                                    FeedbackReviewScreen(
                                        state = state,
                                        onSuggestionChange = viewModel::onSuggestionChanged,
                                        onEditAspect = viewModel::editAspectFromReview,
                                        onBack = viewModel::navigateBack,
                                        onSubmitClick = viewModel::submitSurvey,
                                        onConfirmFinishAndLock = viewModel::confirmFinishAndLock
                                    )
                                }
                                SurveyStep.COMPLETED_RECEIPT -> {
                                    val receipt = state.completedReceipt
                                    if (receipt != null) {
                                        CompletedReceiptScreen(
                                            receipt = receipt,
                                            onUseNewPinClick = viewModel::startNewPinSession
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
