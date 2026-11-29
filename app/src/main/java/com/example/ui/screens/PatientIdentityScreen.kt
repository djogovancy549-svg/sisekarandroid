package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SurveyCatalog
import com.example.ui.SurveyUiState
import com.example.ui.components.SelectablePillGroup
import com.example.ui.components.SurveyStepHeader

@Composable
fun PatientIdentityScreen(
    state: SurveyUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onAnonymousToggle: (Boolean) -> Unit,
    onGenderSelect: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onEducationSelect: (String) -> Unit,
    onOccupationSelect: (String) -> Unit,
    onServiceUnitSelect: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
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
                            text = "PIN ${pinInfo?.pin ?: state.pinInput} Terverifikasi",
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
                            placeholder = { Text("Contoh: Maria Yosefina") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null
                                )
                            },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                    }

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
                    }
                }
            }

            // Service Unit Card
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
                        text = "Pilih unit pelayanan RSUD Aeramo yang baru saja Anda kunjungi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SelectablePillGroup(
                        options = SurveyCatalog.serviceUnits,
                        selectedOption = state.serviceUnit,
                        onSelect = onServiceUnitSelect,
                        tagPrefix = "service_chip"
                    )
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
                    text = "Lanjut ke Kuesioner (9 Aspek)",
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
}
