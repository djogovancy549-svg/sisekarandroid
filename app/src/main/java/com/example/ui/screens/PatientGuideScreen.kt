package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SurveyCatalog
import com.example.ui.theme.Rating1Color
import com.example.ui.theme.Rating2Color
import com.example.ui.theme.Rating3Color
import com.example.ui.theme.Rating4Color

private data class GuideAspectSummary(
    val number: Int,
    val title: String,
    val desc: String,
    val accent: Color
)

private val SevenAspectSummaries = listOf(
    GuideAspectSummary(1, "Kenyamanan Kamar & Tempat Tidur", "Kenyamanan matras, sprei bersih, sirkulasi udara & suhu ruangan.", Color(0xFF1D4ED8)),
    GuideAspectSummary(2, "Kebersihan Kamar & Kamar Mandi", "Kebersihan lantai, ketersediaan air mengalir, kehigienisan sanitasi.", Color(0xFF047857)),
    GuideAspectSummary(3, "Ketersediaan & Kualitas Fasilitas", "Lampu penerangan, tiang infus, bel panggilan, fasilitas pendukung.", Color(0xFFB45309)),
    GuideAspectSummary(4, "Ketenangan & Keamanan Lingkungan", "Suasana tenang waktu istirahat malam, ketertiban jam kunjung.", Color(0xFF6D28D9)),
    GuideAspectSummary(5, "Frekuensi Kunjungan Dokter (Visite)", "Keteraturan dokter memeriksa perkembangan kesehatan pasien.", Color(0xFF0369A1)),
    GuideAspectSummary(6, "Kejelasan Informasi Penjelasan Dokter", "Bahasa mudah dipahami mengenai diagnosa, obat, & tindakan.", Color(0xFF4338CA)),
    GuideAspectSummary(7, "Ketersediaan & Responsivitas Perawat", "Kecepatan perawat datang membantu dengan ramah saat dibutuhkan.", Color(0xFF0F766E))
)

@Composable
fun PatientGuideScreen(
    onStartSurvey: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0B4F6C),
                                    Color(0xFF06364B),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                        .padding(22.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_pemda_nagekeo),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(120.dp)
                            .alpha(0.10f),
                        contentScale = ContentScale.Fit
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFB7185),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Panduan Pasien & Keluarga • RSUD Aeramo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBFDBFE),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "Petunjuk Pengisian Survei Evaluasi Pelayanan Pasien",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "Terima kasih telah mempercayakan perawatan kesehatan Anda di RSUD Aeramo Kabupaten Nagekeo. Penilaian jujur Anda sangat berharga untuk kemajuan fasilitas dan keramahan pelayanan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0F2FE)
                        )

                        Button(
                            onClick = onStartSurvey,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF38BDF8),
                                contentColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .testTag("guide_start_survey_top")
                        ) {
                            Text(
                                text = "Mulai Isi Formulir Survei",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 7 Aspek Pelayanan Card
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "7 Aspek Utama Evaluasi Pelayanan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Kuesioner disusun sesuai unit pelayanan untuk menilai pengalaman Anda secara menyeluruh:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SevenAspectSummaries.forEach { item ->
                        Surface(
                            color = item.accent.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, item.accent.copy(alpha = 0.18f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(item.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${item.number}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Practical Guide Cards
            GuideInfoCard(
                icon = Icons.Default.HowToReg,
                iconTint = Color(0xFF0B4F6C),
                title = "1. Siapa yang Mengisi Formulir?",
                bullets = listOf(
                    "Pasien yang sedang atau telah menerima layanan di RSUD Aeramo.",
                    "Keluarga atau wali pendamping apabila pasien membutuhkan bantuan."
                )
            )

            GuideInfoCard(
                icon = Icons.Default.Shield,
                iconTint = Color(0xFF059669),
                title = "2. Jaminan Kerahasiaan Jawaban",
                bullets = listOf(
                    "Nama pasien bersifat opsional (dapat memilih mode Anonim).",
                    "Penilaian bersifat rahasia dan tidak memengaruhi perawatan medis Anda."
                )
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFD97706).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = Color(0xFFD97706)
                            )
                        }
                        Text(
                            text = "3. Sesi Waktu Pelaksanaan Survei",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShiftGuideChip(
                            title = "Sesi Pagi – Siang",
                            hours = "08.00 – 14.00 WITA",
                            modifier = Modifier.weight(1f)
                        )
                        ShiftGuideChip(
                            title = "Sesi Siang – Malam",
                            hours = "14.00 – 20.00 WITA",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            GuideInfoCard(
                icon = Icons.Default.Description,
                iconTint = Color(0xFF0284C7),
                title = "4. Tahapan Singkat Pengisian",
                bullets = listOf(
                    "Masukkan 6-digit PIN satu kali pakai yang diberikan petugas.",
                    "Lengkapi profil singkat (tanggal, jam survei, kamar, dan unit layanan).",
                    "Pilih salah satu skala nilai 1–4 pada setiap pertanyaan evaluasi.",
                    "Tulis saran opsional lalu tekan Kirim untuk mengunci tanda terima."
                )
            )

            // 4-Scale Rating Legend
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B)
                        )
                        Text(
                            text = "Panduan 4 Skala Penilaian",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    SurveyCatalog.defaultScaleOptions.forEach { opt ->
                        val accent = when (opt.value) {
                            1 -> Rating1Color
                            2 -> Rating2Color
                            3 -> Rating3Color
                            else -> Rating4Color
                        }
                        Surface(
                            color = accent.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = opt.emoji, fontSize = 26.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Nilai ${opt.value} • ${opt.label}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = opt.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom CTA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sudah memahami panduan? Mari wujudkan pelayanan kesehatan terbaik di Nagekeo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onStartSurvey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("guide_start_survey_bottom"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Buka Formulir Evaluasi Sekarang",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GuideInfoCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    bullets: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ShiftGuideChip(
    title: String,
    hours: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = hours,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
