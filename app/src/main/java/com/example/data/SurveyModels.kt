package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PingResponse(
    val success: Boolean? = null,
    val status: String? = null,
    val message: String? = null,
    val timestamp: String? = null
)

@JsonClass(generateAdapter = true)
data class PinValidationResponse(
    val valid: Boolean = false,
    val status: String = "",
    val pin: String? = null,
    val patientName: String? = null,
    val service: String? = null,
    val room: String? = null,
    val label: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class SurveySubmissionRequest(
    val action: String = "submit_survey",
    val id: String,
    val submissionId: String,
    val patientPin: String,
    val pin: String,
    val tanggalSurvei: String,
    val jamSurvei: String,
    val namaPasien: String,
    val jenisKelamin: String,
    val pendidikan: String,
    val usia: String,
    val pekerjaan: String,
    val jenisLayanan: String,
    val q1: Int,
    val q2: Int,
    val q3: Int,
    val q4: Int,
    val q5: Int,
    val q6: Int,
    val q7: Int,
    val q8: Int,
    val q9: Int,
    val averageScore: Double,
    val ikmScore: Double,
    val mutuLayanan: String,
    val saran: String,
    val devicePlatform: String = "Smartphone (HP)"
)

@JsonClass(generateAdapter = true)
data class SurveySubmissionResponse(
    val status: String? = null,
    val success: Boolean? = null,
    val message: String? = null,
    val surveyId: String? = null
)

data class SurveyAspect(
    val id: String,
    val number: Int,
    val code: String,
    val title: String,
    val question: String,
    val hint: String,
    val labels: List<String>
)

data class CompletedReceipt(
    val submissionId: String,
    val pin: String,
    val patientName: String,
    val serviceUnit: String,
    val dateStr: String,
    val timeStr: String,
    val averageScore: Double,
    val ikmScore: Double,
    val mutuLayanan: String
)

object SurveyCatalog {
    val serviceUnits = listOf(
        "Rawat Inap",
        "Rawat Jalan / Poliklinik",
        "IGD (Instalasi Gawat Darurat)",
        "Kebidanan & Kandungan (Ruang Bersalin / VK)",
        "Farmasi / Apotek",
        "Laboratorium",
        "Radiologi",
        "Poli Gigi",
        "Layanan Lainnya"
    )

    val genders = listOf("Laki-laki", "Perempuan")

    fun toSheetGenderCode(label: String): String {
        return when {
            label.equals("Perempuan", ignoreCase = true) || label.equals("P", ignoreCase = true) -> "P"
            else -> "L"
        }
    }

    val educationLevels = listOf(
        "SD",
        "SMP",
        "SMA",
        "D3",
        "S1",
        "S2"
    )

    val occupations = listOf(
        "PNS",
        "TNI",
        "POLRI",
        "SWASTA",
        "WIRAUSAHA",
        "LAINNYA"
    )

    val aspects = listOf(
        SurveyAspect(
            id = "q1",
            number = 1,
            code = "U1",
            title = "Persyaratan Pelayanan",
            question = "Bagaimana pendapat Saudara tentang kesesuaian persyaratan pelayanan dengan jenis pelayanannya?",
            hint = "Kelengkapan berkas pendaftaran, rujukan, atau syarat administrasi.",
            labels = listOf("Tidak Sesuai", "Kurang Sesuai", "Sesuai", "Sangat Sesuai")
        ),
        SurveyAspect(
            id = "q2",
            number = 2,
            code = "U2",
            title = "Prosedur Pelayanan",
            question = "Bagaimana pemahaman Saudara tentang kemudahan prosedur pelayanan di RSUD Aeramo?",
            hint = "Alur pelayanan mulai dari pendaftaran hingga tindakan medis.",
            labels = listOf("Tidak Mudah", "Kurang Mudah", "Mudah", "Sangat Mudah")
        ),
        SurveyAspect(
            id = "q3",
            number = 3,
            code = "U3",
            title = "Waktu Pelayanan",
            question = "Bagaimana pendapat Saudara tentang kecepatan waktu dalam memberikan pelayanan?",
            hint = "Waktu tunggu pendaftaran, pemeriksaan dokter, atau pengambilan obat.",
            labels = listOf("Tidak Cepat", "Kurang Cepat", "Cepat", "Sangat Cepat")
        ),
        SurveyAspect(
            id = "q4",
            number = 4,
            code = "U4",
            title = "Biaya / Tarif Pelayanan",
            question = "Bagaimana pendapat Saudara tentang kewajaran biaya atau tarif dalam pelayanan?",
            hint = "Kesesuaian tarif resmi / jaminan BPJS Kesehatan tanpa pungutan liar.",
            labels = listOf("Sangat Mahal", "Cukup Mahal", "Murah / Wajar", "Gratis / Sangat Wajar")
        ),
        SurveyAspect(
            id = "q5",
            number = 5,
            code = "U5",
            title = "Kompetensi Petugas (NAKES)",
            question = "Bagaimana pendapat Saudara tentang kompetensi dan kemampuan petugas dalam pelayanan?",
            hint = "Ketepatan, keterampilan, dan kejelasan tindakan dokter maupun perawat.",
            labels = listOf("Tidak Kompeten", "Kurang Kompeten", "Kompeten", "Sangat Kompeten")
        ),
        SurveyAspect(
            id = "q6",
            number = 6,
            code = "U6",
            title = "Pelayanan Informasi Medis",
            question = "Bagaimana pendapat Saudara tentang kejelasan informasi layanan & penjelasan medis?",
            hint = "Kejelasan penjelasan kondisi kesehatan, obat, serta alur perawatan.",
            labels = listOf("Tidak Jelas", "Kurang Jelas", "Jelas", "Sangat Jelas")
        ),
        SurveyAspect(
            id = "q7",
            number = 7,
            code = "U7",
            title = "Perilaku & Keramahan Petugas",
            question = "Bagaimana pendapat Saudara tentang perilaku, kesopanan, dan keramahan petugas?",
            hint = "Sikap empati, salam, sapa, dan kesabaran staf dalam melayani.",
            labels = listOf("Tidak Sopan", "Kurang Sopan", "Sopan & Ramah", "Sangat Sopan & Ramah")
        ),
        SurveyAspect(
            id = "q8",
            number = 8,
            code = "U8",
            title = "Fasilitas & Sarana Prasarana",
            question = "Bagaimana pendapat Saudara tentang kualitas sarana, prasarana, dan kebersihan fasilitas?",
            hint = "Kenyamanan ruang tunggu, kamar rawat, toilet, dan kebersihan area RS.",
            labels = listOf("Buruk", "Cukup", "Baik", "Sangat Baik")
        ),
        SurveyAspect(
            id = "q9",
            number = 9,
            code = "U9",
            title = "Penanganan Keluhan",
            question = "Bagaimana pendapat Saudara tentang penanganan pengaduan, saran, dan masukan?",
            hint = "Respons petugas jika ada kendala, pertanyaan, atau keluhan pasien.",
            labels = listOf("Tidak Ada", "Ada Tetapi Kurang Berfungsi", "Berfungsi Kurang Maksimal", "Dikelola Dengan Baik")
        )
    )

    fun computeIkmMutu(ikmScore: Double): String {
        return when {
            ikmScore >= 88.31 -> "Sangat Baik (A)"
            ikmScore >= 76.61 -> "Baik (B)"
            ikmScore >= 65.0 -> "Cukup (C)"
            else -> "Kurang Baik (D)"
        }
    }
}
