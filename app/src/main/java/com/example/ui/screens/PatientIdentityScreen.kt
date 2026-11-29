package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SecurityUtils
import com.example.data.ServiceKey
import com.example.data.SurveyCatalog
import com.example.ui.SurveyUiState
import com.example.ui.components.SelectablePillGroup
import com.example.ui.components.SurveyStepHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientIdentityScreen(
    state: SurveyUiState,
    onBack: () -> Unit,
    onDateChange: (String) -> Unit,
    onShiftSelect: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onAnonymousToggle: (Boolean) -> Unit,
    onRoomChange: (String) -> Unit,
    onGenderSelect: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onEducationSelect: (String) -> Unit,
    onOccupationSelect: (String) -> Unit,
    onOccupationOtherChange: (String) -> Unit,
    onServiceKeySelect: (ServiceKey) -> Unit,
    onCustomServiceNameChange: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showDatePicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SurveyStepHeader(
                stepTitle = "Data Responden",
                stepSubtitle = "Langkah 1 dari 3 • Profil Singkat & Unit Layanan",
                progressFraction = 0.2f,
                onBackClick = onBack
            )

            // Verified PIN Banner
            val pinInfo = state.verifiedPinInfo
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "PIN Terverifikasi",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PIN ${SecurityUtils.maskPin(pinInfo?.pin ?: state.pinInput)} Terverifikasi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        val detailParts = listOfNotNull(
                            pinInfo?.patientName?.takeIf { it.isNotBlank() }?.let { "Pasien: $it" },
                            pinInfo?.service?.takeIf { it.isNotBlank() }?.let { "Unit: $it" },
                            pinInfo?.room?.takeIf { it.isNotBlank() }?.let { "Ruang: $it" }
                        )
                        Text(
                            text = if (detailParts.isNotEmpty()) {
                                detailParts.joinToString(" • ")
                            } else {
                                "Siap untuk pengisian survei sekali pakai."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Tanggal & Jam Survey Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Waktu Pelayanan & Survei",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true }
                            .testTag("survey_date_picker_field"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Pilih tanggal survei",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Tanggal Survei",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.surveyDate,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Ubah",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Jam Survey",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SelectablePillGroup(
                            options = SurveyCatalog.shiftOptions,
                            selectedOption = state.surveyShift,
                            onSelect = onShiftSelect,
                            tagPrefix = "shift_chip"
                        )
                    }
                }
            }

            // Patient Identity Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kirim sebagai Anonim",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Identitas nama Anda dirahasiakan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isAnonymous,
                            onCheckedChange = onAnonymousToggle,
                            modifier = Modifier.testTag("anonymous_switch")
                        )
                    }

                    AnimatedVisibility(visible = !state.isAnonymous) {
                        OutlinedTextField(
                            value = state.patientName,
                            onValueChange = onNameChange,
                            label = { Text("Nama Pasien / Keluarga (Opsional)") },
                            placeholder = { Text("Boleh dikosongkan jika ingin anonim...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null
                                )
                            },
                            supportingText = if (!pinInfo?.patientName.isNullOrBlank()) {
                                { Text("Terhubung otomatis dari PIN pasien") }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("patient_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = state.room,
                        onValueChange = onRoomChange,
                        label = { Text("Kamar / Ruangan (Opsional)") },
                        placeholder = { Text("Contoh: Kamar Mawar 102, Poli Dalam...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MeetingRoom,
                                contentDescription = null
                            )
                        },
                        supportingText = if (!pinInfo?.room.isNullOrBlank()) {
                            { Text("Terhubung otomatis dari PIN pasien") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("patient_room_input")
                    )

                    OutlinedTextField(
                        value = state.age,
                        onValueChange = onAgeChange,
                        label = { Text("Usia (Tahun)") },
                        placeholder = { Text("35") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("patient_age_input")
                    )

                    AnimatedVisibility(visible = state.identityError != null) {
                        Text(
                            text = state.identityError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Jenis Kelamin",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SelectablePillGroup(
                            options = SurveyCatalog.genders,
                            selectedOption = state.gender,
                            onSelect = onGenderSelect,
                            tagPrefix = "gender_chip"
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pendidikan Terakhir",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SelectablePillGroup(
                            options = SurveyCatalog.educationLevels,
                            selectedOption = state.education,
                            onSelect = onEducationSelect,
                            tagPrefix = "education_chip"
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pekerjaan",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SelectablePillGroup(
                            options = SurveyCatalog.occupations,
                            selectedOption = state.occupation,
                            onSelect = onOccupationSelect,
                            tagPrefix = "occupation_chip"
                        )
                        AnimatedVisibility(visible = state.occupation == "LAINNYA") {
                            OutlinedTextField(
                                value = state.occupationOther,
                                onValueChange = onOccupationOtherChange,
                                label = { Text("Sebutkan Jenis Pekerjaan (Opsional)") },
                                placeholder = { Text("Contoh: Petani, Pelajar, Ibu Rumah Tangga...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("occupation_other_input")
                            )
                        }
                    }
                }
            }

            // Service Unit Card
            val activeOption = SurveyCatalog.getServiceOption(state.serviceKey)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Unit Layanan yang Dinilai",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pertanyaan kuesioner akan otomatis menyesuaikan jenis layanan yang Anda pilih.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SelectablePillGroup(
                        options = SurveyCatalog.serviceUnitOptions.map { it.label },
                        selectedOption = activeOption.label,
                        onSelect = { selectedLabel ->
                            val matched = SurveyCatalog.serviceUnitOptions.firstOrNull { it.label == selectedLabel }
                            if (matched != null) {
                                onServiceKeySelect(matched.key)
                            }
                        },
                        tagPrefix = "service_chip"
                    )

                    AnimatedVisibility(visible = state.serviceKey == ServiceKey.LAINNYA) {
                        OutlinedTextField(
                            value = state.customServiceName,
                            onValueChange = onCustomServiceNameChange,
                            label = { Text("Nama Unit / Poli Lainnya") },
                            placeholder = { Text("Ketik nama poli atau unit di RSUD Aeramo...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_service_input")
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Unit Terpilih: ${activeOption.description} (${state.activeQuestions.size} Soal Evaluasi)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_questionnaire_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Lanjut ke Kuesioner (${state.activeQuestions.size} Soal)",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("Asia/Makassar")
                            }
                            onDateChange(fmt.format(Date(millis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
