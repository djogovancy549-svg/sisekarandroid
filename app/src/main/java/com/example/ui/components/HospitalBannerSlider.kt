package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Scanner
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class BannerSlideItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tag: String,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

private val BannerSlides = listOf(
    BannerSlideItem(
        id = 1,
        title = "Gedung Utama & Pelayanan RSUD Aeramo",
        subtitle = "Pusat Layanan Kesehatan Terpadu, Modern & Terpercaya Kabupaten Nagekeo",
        tag = "RSUD Aeramo Nagekeo",
        icon = Icons.Default.Apartment,
        gradientStart = Color(0xFF0B4F6C),
        gradientEnd = Color(0xFF06364B)
    ),
    BannerSlideItem(
        id = 2,
        title = "Pelayanan Rawat Inap Nyaman & Higienis",
        subtitle = "Fasilitas kamar berstandar dengan kebersihan, ketenangan & kenyamanan optimal",
        tag = "Kenyamanan Pasien",
        icon = Icons.Default.Bed,
        gradientStart = Color(0xFF0F766E),
        gradientEnd = Color(0xFF064E3B)
    ),
    BannerSlideItem(
        id = 3,
        title = "Pemeriksaan & Konsultasi Dokter Spesialis",
        subtitle = "Pelayanan medis komprehensif, komunikatif, dan penuh dedikasi untuk kesembuhan",
        tag = "Dokter Spesialis & Umum",
        icon = Icons.Default.MedicalServices,
        gradientStart = Color(0xFF1D4ED8),
        gradientEnd = Color(0xFF1E3A8A)
    ),
    BannerSlideItem(
        id = 4,
        title = "Instalasi Gawat Darurat (IGD) 24 Jam",
        subtitle = "Kesiapsiagaan penanganan gawat darurat cepat, sigap, dan profesional setiap saat",
        tag = "Siaga 24 Jam",
        icon = Icons.Default.LocalHospital,
        gradientStart = Color(0xFFBE123C),
        gradientEnd = Color(0xFF881337)
    ),
    BannerSlideItem(
        id = 5,
        title = "Keperawatan Responsif & Penuh Empati",
        subtitle = "Perawat dan bidan yang ramah, cekatan, dan siap melayani dengan ketulusan hati",
        tag = "Pelayanan Humanis",
        icon = Icons.Default.Favorite,
        gradientStart = Color(0xFF0369A1),
        gradientEnd = Color(0xFF0C4A6E)
    ),
    BannerSlideItem(
        id = 6,
        title = "Instalasi Farmasi & Pelayanan Obat Cepat",
        subtitle = "Ketersediaan obat bermutu, informasi penggunaan jelas, dan penyerahan tepat waktu",
        tag = "Obat Terjamin & Akurat",
        icon = Icons.Default.LocalPharmacy,
        gradientStart = Color(0xFF047857),
        gradientEnd = Color(0xFF064E3B)
    ),
    BannerSlideItem(
        id = 7,
        title = "Laboratorium Diagnostik Terintegrasi",
        subtitle = "Pemeriksaan laboratorium akurat didukung teknologi mutakhir dan analis kompeten",
        tag = "Diagnostik Akurat",
        icon = Icons.Default.Biotech,
        gradientStart = Color(0xFF4338CA),
        gradientEnd = Color(0xFF312E81)
    ),
    BannerSlideItem(
        id = 8,
        title = "Pelayanan Radiologi & Pencitraan Medis",
        subtitle = "Fasilitas rontgen dan radiodiagnostik modern untuk penegakan diagnosis presisi",
        tag = "Pencitraan Medis",
        icon = Icons.Default.Scanner,
        gradientStart = Color(0xFF0F766E),
        gradientEnd = Color(0xFF115E59)
    ),
    BannerSlideItem(
        id = 9,
        title = "Pelayanan Kebidanan & Kesehatan Ibu Anak",
        subtitle = "Perawatan persalinan aman, ramah ibu dan anak, serta pendampingan profesional",
        tag = "Ibu & Anak Sehat",
        icon = Icons.Default.ChildFriendly,
        gradientStart = Color(0xFF9F1239),
        gradientEnd = Color(0xFF4C0519)
    ),
    BannerSlideItem(
        id = 10,
        title = "Lingkungan Rumah Sakit Asri & Ramah Pasien",
        subtitle = "Komitmen mutu berkelanjutan demi kepuasan dan keselamatan masyarakat Nagekeo",
        tag = "Keselamatan Pasien",
        icon = Icons.Default.VerifiedUser,
        gradientStart = Color(0xFF0B4F6C),
        gradientEnd = Color(0xFF0F766E)
    )
)

@Composable
fun HospitalBannerSlider(
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { BannerSlides.size })
    val scope = rememberCoroutineScope()
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(isPaused) {
        while (!isPaused) {
            delay(5000L)
            val nextPage = (pagerState.currentPage + 1) % BannerSlides.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hospital_banner_slider"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val slide = BannerSlides[page]
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hospital_welcome),
                            contentDescription = slide.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.38f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            slide.gradientStart.copy(alpha = 0.88f),
                                            slide.gradientEnd.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        // Watermark icon on right background
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.10f),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 24.dp)
                                .size(120.dp)
                        )

                        // Bottom slide copy
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp, end = 52.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.30f),
                                    shape = RoundedCornerShape(50)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = slide.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Top-left official Pemda Nagekeo badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    color = Color(0xCC0F172A),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_pemda_nagekeo),
                                contentDescription = "Logo Pemerintah Kabupaten Nagekeo",
                                modifier = Modifier
                                    .padding(3.dp)
                                    .size(22.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Column {
                            Text(
                                text = "DINAS KESEHATAN • NAGEKEO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "RSUD AERAMO",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Top-right counter + play/pause
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color(0xCC0F172A),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${BannerSlides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0F172A))
                            .testTag("banner_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "Lanjutkan slide" else "Jeda slide",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Right chevron for quick next slide
                IconButton(
                    onClick = {
                        scope.launch {
                            val next = (pagerState.currentPage + 1) % BannerSlides.size
                            pagerState.animateScrollToPage(next)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x990F172A))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Slide berikutnya",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = {
                        scope.launch {
                            val prev = (pagerState.currentPage - 1 + BannerSlides.size) % BannerSlides.size
                            pagerState.animateScrollToPage(prev)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x990F172A))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Slide sebelumnya",
                        tint = Color.White
                    )
                }
            }

            // Bottom dot indicator strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BannerSlides.forEachIndexed { idx, _ ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(7.dp)
                                .width(if (active) 22.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) Color(0xFF38BDF8) else Color(0xFF475569)
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Geser layanan RSUD Aeramo",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    maxLines = 1
                )
            }
        }
    }
}
