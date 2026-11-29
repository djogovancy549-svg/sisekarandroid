package com.example.data

import com.squareup.moshi.JsonClass
import kotlin.math.roundToInt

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
data class AnsweredDetailItem(
    val qIndex: Int,
    val id: String,
    val aspek: String,
    val uraian: String,
    val score: Int,
    val label: String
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
    val ruangan: String = "",
    val jenisKelamin: String,
    val pendidikan: String,
    val usia: String,
    val pekerjaan: String,
    val pekerjaanLainnya: String? = null,
    val jenisLayanan: String,
    val answeredDetails: List<AnsweredDetailItem> = emptyList(),
    val q1: Double,
    val q2: Double,
    val q3: Double,
    val q4: Double,
    val q5: Double,
    val q6: Double,
    val q7: Double,
    val q8: Double,
    val q9: Double,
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

enum class ServiceKey(val id: String) {
    RAWAT_INAP("rawat_inap"),
    RAWAT_JALAN("rawat_jalan"),
    IGD("igd"),
    KEBIDANAN("kebidanan"),
    FARMASI("farmasi"),
    LABORATORIUM("laboratorium"),
    RADIOLOGI("radiologi"),
    LAINNYA("lainnya")
}

data class ServiceUnitOption(
    val key: ServiceKey,
    val label: String,
    val description: String
)

data class SurveyOptionItem(
    val value: Int,
    val label: String,
    val emoji: String,
    val description: String = ""
)

data class SurveyQuestionItem(
    val id: String,
    val number: Int,
    val targetPoint: String,
    val aspek: String,
    val uraian: String,
    val hint: String,
    val options: List<SurveyOptionItem>
)

data class CompletedReceipt(
    val submissionId: String,
    val pin: String,
    val patientName: String,
    val room: String = "",
    val serviceUnit: String,
    val dateStr: String,
    val timeStr: String,
    val averageScore: Double,
    val ikmScore: Double,
    val mutuLayanan: String
)

data class ComputedSurveyMetrics(
    val pointAverages: Map<String, Double>,
    val averageScore: Double,
    val ikmScore: Double,
    val mutuLayanan: String
)

object SurveyCatalog {

    val hospitalKabupaten = "PEMERINTAH KABUPATEN NAGEKEO"
    val hospitalDinas = "DINAS KESEHATAN"
    val hospitalName = "RSUD AERAMO"
    val hospitalAddress = "Jln. Prof. W. Z. Johanes, Kec. Aesesa, Kab. Nagekeo, NTT"

    val defaultScaleOptions: List<SurveyOptionItem> = listOf(
        SurveyOptionItem(1, "Kurang / Tidak Puas", "😡", "Pelayanan atau fasilitas jauh di bawah harapan."),
        SurveyOptionItem(2, "Cukup / Kurang Baik", "😮", "Pelayanan belum optimal dan perlu perbaikan."),
        SurveyOptionItem(3, "Baik / Puas", "😊", "Pelayanan ramah, tertib, dan sesuai standar."),
        SurveyOptionItem(4, "Sangat Baik / Prima", "🤩", "Pelayanan prima, cepat, bersih, dan memuaskan.")
    )

    val shiftOptions = listOf(
        "08.00 – 14.00 WITA",
        "14.00 – 20.00 WITA"
    )

    val serviceUnitOptions = listOf(
        ServiceUnitOption(
            key = ServiceKey.RAWAT_INAP,
            label = "Rawat Inap",
            description = "Bangsal & kamar perawatan pasien inap (Ruang Mawar, Melati, Anak, ICU, dll.)"
        ),
        ServiceUnitOption(
            key = ServiceKey.RAWAT_JALAN,
            label = "Rawat Jalan / Poliklinik",
            description = "Poli Penyakit Dalam, Bedah, Anak, Saraf, THT, Mata, Gigi & Umum"
        ),
        ServiceUnitOption(
            key = ServiceKey.IGD,
            label = "IGD (Instalasi Gawat Darurat)",
            description = "Penanganan kegawatdaruratan medis 24 jam"
        ),
        ServiceUnitOption(
            key = ServiceKey.KEBIDANAN,
            label = "Kebidanan & Kandungan (Ruang Bersalin / VK)",
            description = "Pelayanan persalinan, KIA, dan perawatan ibu & bayi"
        ),
        ServiceUnitOption(
            key = ServiceKey.FARMASI,
            label = "Farmasi / Apotek",
            description = "Penyerahan obat resep, informasi dosis & pelayanan apotek"
        ),
        ServiceUnitOption(
            key = ServiceKey.LABORATORIUM,
            label = "Laboratorium",
            description = "Pengambilan sampel darah, pemeriksaan klinik & penyerahan hasil"
        ),
        ServiceUnitOption(
            key = ServiceKey.RADIOLOGI,
            label = "Radiologi",
            description = "Pelayanan foto rontgen, USG, dan pencitraan diagnostik"
        ),
        ServiceUnitOption(
            key = ServiceKey.LAINNYA,
            label = "Layanan Lainnya",
            description = "Unit pelayanan pendukung lainnya di RSUD Aeramo"
        )
    )

    val serviceUnits: List<String> = serviceUnitOptions.map { it.label }

    val genders = listOf("Laki-laki", "Perempuan")

    fun toSheetGenderCode(label: String): String {
        return when {
            label.equals("Perempuan", ignoreCase = true) || label.equals("P", ignoreCase = true) -> "P"
            else -> "L"
        }
    }

    val educationLevels = listOf("SD", "SMP", "SMA", "D3", "S1", "S2")

    val occupations = listOf("PNS", "TNI", "POLRI", "SWASTA", "WIRAUSAHA", "LAINNYA")

    fun mapServiceTextToKey(text: String?): ServiceKey {
        if (text.isNullOrBlank()) return ServiceKey.RAWAT_INAP
        val lower = text.lowercase()
        return when {
            lower.contains("jalan") || lower.contains("poli") -> ServiceKey.RAWAT_JALAN
            lower.contains("igd") || lower.contains("darurat") -> ServiceKey.IGD
            lower.contains("vk") || lower.contains("bidan") || lower.contains("kandungan") || lower.contains("kia") -> ServiceKey.KEBIDANAN
            lower.contains("farmasi") || lower.contains("obat") || lower.contains("apotek") -> ServiceKey.FARMASI
            lower.contains("radiologi") || lower.contains("rontgen") -> ServiceKey.RADIOLOGI
            lower.contains("lab") -> ServiceKey.LABORATORIUM
            lower.contains("inap") || lower.contains("bangsal") || lower.contains("kamar") || lower.contains("mawar") -> ServiceKey.RAWAT_INAP
            else -> ServiceKey.RAWAT_INAP
        }
    }

    fun getServiceOption(key: ServiceKey): ServiceUnitOption {
        return serviceUnitOptions.firstOrNull { it.key == key } ?: serviceUnitOptions.first()
    }

    private fun opts(
        l1: String, l2: String, l3: String, l4: String,
        e1: String = "😖", e2: String = "😟", e3: String = "😊", e4: String = "🤩"
    ): List<SurveyOptionItem> = listOf(
        SurveyOptionItem(1, l1, e1),
        SurveyOptionItem(2, l2, e2),
        SurveyOptionItem(3, l3, e3),
        SurveyOptionItem(4, l4, e4)
    )

    private fun speedOpts(l1: String, l2: String, l3: String, l4: String) =
        opts(l1, l2, l3, l4, e1 = "⌛", e2 = "⏳", e3 = "⚡", e4 = "🚀")

    private val fullNineAspectQuestions: List<SurveyQuestionItem> = listOf(
        SurveyQuestionItem(
            id = "gen_q1",
            number = 1,
            targetPoint = "q1",
            aspek = "Persyaratan Pelayanan",
            uraian = "Menurut Bapak/Ibu, bagaimana kesesuaian persyaratan administrasi dan berkas dengan jenis pelayanan yang dibutuhkan?",
            hint = "Kelengkapan berkas pendaftaran, BPJS/JKN, atau surat rujukan.",
            options = opts("Tidak sesuai", "Kurang sesuai", "Sesuai", "Sangat sesuai")
        ),
        SurveyQuestionItem(
            id = "gen_q2",
            number = 2,
            targetPoint = "q2",
            aspek = "Aspek Kemudahan Akses dan Prosedur",
            uraian = "Menurut Bapak/Ibu, apakah prosedur untuk mendapatkan pelayanan di ruangan/unit ini mudah dipahami dan dilakukan?",
            hint = "Kejelasan tahapan dari pendaftaran sampai mendapatkan tindakan medis.",
            options = opts("Tidak mudah", "Kurang mudah", "Mudah", "Sangat mudah")
        ),
        SurveyQuestionItem(
            id = "gen_q3",
            number = 3,
            targetPoint = "q3",
            aspek = "Aspek Kecepatan Pelayanan",
            uraian = "Menurut Bapak/Ibu, apakah pelayanan yang diberikan kepada pasien dilakukan dengan cepat?",
            hint = "Waktu tunggu antrean, respons pemeriksaan, maupun penyerahan hasil/obat.",
            options = speedOpts("Tidak cepat", "Kurang cepat", "Cepat", "Sangat cepat")
        ),
        SurveyQuestionItem(
            id = "gen_q4",
            number = 4,
            targetPoint = "q4",
            aspek = "Kewajaran Biaya / Tarif",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang kejelasan dan kewajaran biaya atau tarif pelayanan?",
            hint = "Kesesuaian tarif resmi atau jaminan BPJS tanpa biaya tambahan di luar aturan.",
            options = opts("Sangat mahal", "Cukup mahal", "Wajar / Sesuai", "Gratis / Sangat wajar")
        ),
        SurveyQuestionItem(
            id = "gen_q5",
            number = 5,
            targetPoint = "q5",
            aspek = "Kompetensi Petugas (NAKES)",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang keterampilan dan kompetensi dokter/perawat/petugas dalam melayani?",
            hint = "Ketelitian pemeriksaan, ketepatan tindakan, dan profesionalisme kerja.",
            options = opts("Tidak kompeten", "Kurang kompeten", "Kompeten", "Sangat kompeten")
        ),
        SurveyQuestionItem(
            id = "gen_q6",
            number = 6,
            targetPoint = "q6",
            aspek = "Kejelasan Informasi Medis",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang kejelasan penjelasan dokter/petugas terkait kondisi kesehatan dan pengobatan?",
            hint = "Bahasa mudah dipahami mengenai diagnosa, aturan minum obat, dan perawatan lanjutan.",
            options = opts("Tidak jelas", "Kurang jelas", "Jelas", "Sangat jelas")
        ),
        SurveyQuestionItem(
            id = "gen_q7",
            number = 7,
            targetPoint = "q7",
            aspek = "Perilaku & Keramahan Petugas",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang kesopanan, keramahan, dan kepedulian petugas saat melayani pasien?",
            hint = "Sikap empati, senyum, sapa, dan kesabaran staf.",
            options = opts("Tidak sopan", "Kurang sopan", "Sopan & ramah", "Sangat ramah")
        ),
        SurveyQuestionItem(
            id = "gen_q8",
            number = 8,
            targetPoint = "q8",
            aspek = "Fasilitas & Kebersihan Ruangan",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang kebersihan, kenyamanan, dan kelengkapan sarana prasarana ruangan?",
            hint = "Kenyamanan ruang tunggu/perawatan, kebersihan lantai, toilet, dan ventilasi.",
            options = opts("Buruk / kotor", "Cukup", "Baik & bersih", "Sangat nyaman")
        ),
        SurveyQuestionItem(
            id = "gen_q9",
            number = 9,
            targetPoint = "q9",
            aspek = "Penanganan Keluhan & Pengaduan",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang respons petugas dalam menanggapi pertanyaan, keluhan, atau pengaduan?",
            hint = "Kecepatan dan keterbukaan tindak lanjut apabila terdapat kendala pelayanan.",
            options = opts("Tidak ditanggapi", "Kurang berfungsi", "Ditanggapi baik", "Sangat responsif")
        )
    )

    private val rawatInapQuestions: List<SurveyQuestionItem> = listOf(
        SurveyQuestionItem(
            id = "ri_q1_kamar",
            number = 1,
            targetPoint = "q1",
            aspek = "Kenyamanan Kamar & Tempat Tidur",
            uraian = "Bagaimana pendapat Bapak/Ibu tentang kenyamanan tempat tidur, sprei bersih, sirkulasi udara, dan suhu kamar perawatan?",
            hint = "Kenyamanan kasur, kebersihan linen, AC/ventilasi di Ruang Rawat Inap.",
            options = opts("Tidak nyaman", "Kurang nyaman", "Nyaman", "Sangat nyaman")
        ),
        SurveyQuestionItem(
            id = "ri_q1_bersih",
            number = 2,
            targetPoint = "q1",
            aspek = "Kebersihan Kamar & Kamar Mandi",
            uraian = "Bagaimana penilaian Bapak/Ibu mengenai kebersihan lantai kamar, ketersediaan air mengalir, dan sanitasi toilet?",
            hint = "Kebersihan harian oleh petugas kebersihan serta ketersediaan air bersih.",
            options = opts("Kotor / bau", "Kurang bersih", "Bersih", "Sangat bersih")
        ),
        SurveyQuestionItem(
            id = "ri_q2_fasilitas",
            number = 3,
            targetPoint = "q2",
            aspek = "Aspek Kemudahan Akses dan Prosedur",
            uraian = "Menurut Bapak/Ibu, apakah prosedur untuk mendapatkan pelayanan di ruangan/unit ini mudah dipahami dan dilakukan?",
            hint = "Prosedur penerimaan pasien di bangsal dan kelengkapan perlengkapan kamar.",
            options = opts("Tidak mudah", "Kurang mudah", "Mudah", "Sangat mudah")
        ),
        SurveyQuestionItem(
            id = "ri_q3_perawat",
            number = 4,
            targetPoint = "q3",
            aspek = "Aspek Kecepatan Pelayanan Perawat",
            uraian = "Menurut Bapak/Ibu, apakah pelayanan dan respons perawat ruangan dilakukan dengan cepat saat dibutuhkan?",
            hint = "Ketanggapan perawat jaga pagi, siang, maupun malam.",
            options = speedOpts("Tidak cepat", "Kurang cepat", "Cepat", "Sangat cepat")
        ),
        SurveyQuestionItem(
            id = "ri_q4_biaya",
            number = 5,
            targetPoint = "q4",
            aspek = "Kejelasan Biaya & Administrasi Rawat Inap",
            uraian = "Bagaimana pendapat Anda mengenai kewajaran tarif, kejelasan informasi biaya, atau penggunaan BPJS di rawat inap?",
            hint = "Transparansi pembiayaan dan tidak adanya pungutan di luar ketentuan.",
            options = opts("Tidak Jelas", "Kurang Jelas", "Wajar & Jelas", "Gratis / Sangat Transparan")
        ),
        SurveyQuestionItem(
            id = "ri_q5_visite",
            number = 6,
            targetPoint = "q5",
            aspek = "Kunjungan Dokter (Visite) & Kompetensi Medis",
            uraian = "Bagaimana keteraturan kunjungan (visite) dokter dan ketepatan tindakan medis selama masa perawatan?",
            hint = "Keteraturan dokter memeriksa perkembangan kesehatan pasien tiap hari.",
            options = opts("Jarang / Kurang", "Cukup Teratur", "Teratur & Kompeten", "Sangat Teratur & Profesional")
        ),
        SurveyQuestionItem(
            id = "ri_q6_info",
            number = 7,
            targetPoint = "q6",
            aspek = "Kejelasan Penjelasan Dokter & Perawat",
            uraian = "Apakah dokter dan perawat menjelaskan kondisi kesehatan, rencana tindakan, dan aturan obat dengan bahasa yang mudah dipahami?",
            hint = "Kejelasan komunikasi tim medis kepada pasien dan wali.",
            options = opts("Tidak Jelas", "Kurang Jelas", "Jelas", "Sangat Jelas & Informatif")
        ),
        SurveyQuestionItem(
            id = "ri_q6_tenang",
            number = 8,
            targetPoint = "q6",
            aspek = "Ketenangan & Keamanan Lingkungan",
            uraian = "Bagaimana ketenangan suasana istirahat malam dan ketertiban jam besuk di lingkungan kamar perawatan?",
            hint = "Kenyamanan istirahat tanpa kebisingan berlebih.",
            options = opts("Terganggu / Bising", "Kurang Tenang", "Tenang", "Sangat Tenang & Aman")
        ),
        SurveyQuestionItem(
            id = "ri_q7_ramah",
            number = 9,
            targetPoint = "q7",
            aspek = "Keramahan & Sikap Petugas Ruangan",
            uraian = "Bagaimana sikap sopan santun, senyum, empati, dan keramahan perawat serta petugas ruangan terhadap pasien?",
            hint = "Sikap humanis dalam mendampingi pasien dan keluarga.",
            options = opts("Tidak Ramah", "Kurang Ramah", "Ramah & Sopan", "Sangat Ramah & Penuh Empati")
        ),
        SurveyQuestionItem(
            id = "ri_q8_sarana",
            number = 10,
            targetPoint = "q8",
            aspek = "Sarana Penunjang & Gizi Pasien",
            uraian = "Bagaimana penilaian Anda terhadap fasilitas ruang tunggu keluarga, kebersihan makanan pasien, dan sarana gedung?",
            hint = "Kualitas sarana penunjang kenyamanan pasien dan pendamping.",
            options = opts("Buruk", "Cukup", "Baik", "Sangat Baik")
        ),
        SurveyQuestionItem(
            id = "ri_q9_keluhan",
            number = 11,
            targetPoint = "q9",
            aspek = "Penanganan Keluhan di Ruangan",
            uraian = "Bagaimana kecepatan petugas ruangan dalam menindaklanjuti masukan, permintaan bantuan, atau keluhan Anda?",
            hint = "Kesiapan kepala ruangan dan perawat menyelesaikan kendala pasien.",
            options = opts("Tidak Ditanggapi", "Lambat Ditanggapi", "Ditanggapi Baik", "Sangat Responsif & Solutif")
        )
    )

    private val igdQuestions: List<SurveyQuestionItem> = listOf(
        SurveyQuestionItem(
            id = "igd_q1_triase",
            number = 1,
            targetPoint = "q1",
            aspek = "Kesiapan & Penerimaan Pasien Darurat",
            uraian = "Bagaimana kesiapan petugas IGD dalam menerima pasien gawat darurat serta kemudahan syarat penanganan awal?",
            hint = "Pasien langsung ditangani tanpa dipersulit urusan administrasi awal.",
            options = opts("Dippersulit", "Kurang Siap", "Siap & Mudah", "Sangat Sigap & Memudahkan")
        ),
        SurveyQuestionItem(
            id = "igd_q2_prosedur",
            number = 2,
            targetPoint = "q2",
            aspek = "Alur Penanganan & Triase IGD",
            uraian = "Bagaimana kejelasan alur penanganan triase (prioritas kegawatdaruratan) hingga pemindahan ke ruang tindakan/inap?",
            hint = "Kejelasan koordinasi antara perawat, dokter IGD, dan pendaftaran.",
            options = opts("Membingungkan", "Kurang Jelas", "Jelas & Tertib", "Sangat Tertib & Terarah")
        ),
        SurveyQuestionItem(
            id = "igd_q3_kecepatan",
            number = 3,
            targetPoint = "q3",
            aspek = "Kecepatan Tindakan Gawat Darurat",
            uraian = "Seberapa cepat dokter dan perawat IGD melakukan pemeriksaan serta tindakan penyelamatan pertama?",
            hint = "Waktu tanggap petugas sejak pasien tiba di pintu IGD.",
            options = speedOpts("Sangat Lambat", "Kurang Cepat", "Cepat", "Sangat Cepat (< 5 Menit)")
        ),
        SurveyQuestionItem(
            id = "igd_q5_kompetensi",
            number = 4,
            targetPoint = "q5",
            aspek = "Kompetensi Tim Dokter & Perawat IGD",
            uraian = "Bagaimana penilaian Anda atas keterampilan dan ketenangan dokter/perawat IGD saat melakukan tindakan medis?",
            hint = "Ketepatan penanganan kegawatan medis maupun luka/trauma.",
            options = opts("Tidak Kompeten", "Kurang Terampil", "Terampil", "Sangat Kompeten & Profesional")
        ),
        SurveyQuestionItem(
            id = "igd_q6_info",
            number = 5,
            targetPoint = "q6",
            aspek = "Informasi Kondisi Darurat kepada Keluarga",
            uraian = "Apakah dokter/perawat IGD memberikan informasi yang jelas terkait kondisi pasien dan tindakan lanjutan kepada keluarga?",
            hint = "Kejelasan komunikasi rencana observasi, rujukan, atau rawat inap.",
            options = opts("Tidak Jelas", "Kurang Jelas", "Jelas", "Sangat Jelas & Menenangkan")
        ),
        SurveyQuestionItem(
            id = "igd_q7_sikap",
            number = 6,
            targetPoint = "q7",
            aspek = "Sikap Tenang & Empati Petugas IGD",
            uraian = "Bagaimana sikap ramah, kesabaran, dan empati tim IGD dalam melayani pasien serta menenangkan keluarga?",
            hint = "Sikap sigap namun tetap santun dalam kondisi mendesak.",
            options = opts("Tidak Ramah", "Kurang Ramah", "Ramah & Empati", "Sangat Ramah & Penuh Kepedulian")
        ),
        SurveyQuestionItem(
            id = "igd_q8_fasilitas",
            number = 7,
            targetPoint = "q8",
            aspek = "Fasilitas Brankar, Alat Medis & Kebersihan IGD",
            uraian = "Bagaimana kelengkapan dan kebersihan brankar, tirai pembatas, peralatan darurat, dan area tunggu IGD?",
            hint = "Ketersediaan tempat tidur IGD, kebersihan area tindakan, dan privasi pasien.",
            options = opts("Kurang Layak", "Cukup", "Bersih & Layak", "Sangat Lengkap & Higienis")
        ),
        SurveyQuestionItem(
            id = "igd_q9_keluhan",
            number = 8,
            targetPoint = "q9",
            aspek = "Penanganan Pertanyaan & Keluhan di IGD",
            uraian = "Bagaimana petugas IGD merespons pertanyaan atau keluhan mendesak yang disampaikan pasien/keluarga?",
            hint = "Ketersediaan petugas untuk mendengarkan dan membantu solusi.",
            options = opts("Diabaikan", "Lambat", "Ditanggapi Baik", "Sangat Tanggap & Membantu")
        )
    )

    private val rawatJalanQuestions: List<SurveyQuestionItem> = fullNineAspectQuestions.map { q ->
        when (q.targetPoint) {
            "q2" -> q.copy(
                id = "rj_q2",
                aspek = "Alur Antrean & Pemanggilan Poliklinik",
                uraian = "Bagaimana kemudahan alur pendaftaran hingga pemanggilan antrean masuk ke ruang pemeriksaan poliklinik?"
            )
            "q3" -> q.copy(
                id = "rj_q3",
                aspek = "Waktu Tunggu Pemeriksaan Poli",
                uraian = "Bagaimana penilaian Anda mengenai ketepatan jam buka poli dan lama waktu tunggu hingga diperiksa dokter?"
            )
            else -> q.copy(id = "rj_${q.targetPoint}")
        }
    }

    private val kebidananQuestions: List<SurveyQuestionItem> = fullNineAspectQuestions.map { q ->
        when (q.targetPoint) {
            "q3" -> q.copy(
                id = "vk_q3",
                aspek = "Kecepatan Pendampingan Bidan & Dokter",
                uraian = "Seberapa cepat bidan dan dokter kandungan hadir mendampingi saat ibu membutuhkan pemeriksaan atau persalinan?"
            )
            "q7" -> q.copy(
                id = "vk_q7",
                aspek = "Sikap Sabar & Ramah Ibu-Anak",
                uraian = "Bagaimana sikap sabar, lembut, dan penuh empati dari bidan/perawat terhadap ibu hamil/bersalin dan bayi?"
            )
            "q8" -> q.copy(
                id = "vk_q8",
                aspek = "Kebersihan & Privasi Ruang Bersalin/Nifas",
                uraian = "Bagaimana kebersihan, privasi, dan kenyamanan ruang bersalin serta ruang perawatan ibu dan bayi?"
            )
            else -> q.copy(id = "vk_${q.targetPoint}")
        }
    }

    private val farmasiQuestions: List<SurveyQuestionItem> = fullNineAspectQuestions.map { q ->
        when (q.targetPoint) {
            "q3" -> q.copy(
                id = "farm_q3",
                aspek = "Waktu Tunggu Penyiapan Obat",
                uraian = "Bagaimana penilaian Anda tentang kecepatan waktu tunggu penyiapan obat racikan maupun non-racikan di Apotek?"
            )
            "q6" -> q.copy(
                id = "farm_q6",
                aspek = "Kejelasan Informasi Aturan Pakai Obat",
                uraian = "Apakah apoteker/petugas menjelaskan dosis, waktu minum, efek samping, dan cara penyimpanan obat dengan jelas?"
            )
            else -> q.copy(id = "farm_${q.targetPoint}")
        }
    }

    private val labQuestions: List<SurveyQuestionItem> = fullNineAspectQuestions.map { q ->
        when (q.targetPoint) {
            "q3" -> q.copy(
                id = "lab_q3",
                aspek = "Kecepatan Pemeriksaan & Hasil Lab",
                uraian = "Bagaimana ketepatan dan kecepatan waktu pelayanan sejak pengambilan sampel hingga penyerahan hasil laboratorium?"
            )
            "q5" -> q.copy(
                id = "lab_q5",
                aspek = "Keterampilan Petugas Pengambil Sampel",
                uraian = "Bagaimana ketelitian, kehati-hatian, dan keterampilan petugas analis saat mengambil sampel pemeriksaan?"
            )
            else -> q.copy(id = "lab_${q.targetPoint}")
        }
    }

    private val radiologiQuestions: List<SurveyQuestionItem> = fullNineAspectQuestions.map { q ->
        when (q.targetPoint) {
            "q3" -> q.copy(
                id = "rad_q3",
                aspek = "Kecepatan Pemeriksaan & Bacaan Foto",
                uraian = "Bagaimana ketepatan waktu tunggu tindakan rontgen/USG hingga penyerahan hasil bacaan radiologi?"
            )
            "q8" -> q.copy(
                id = "rad_q8",
                aspek = "Kelayakan Alat & Keamanan Ruang Radiologi",
                uraian = "Bagaimana kenyamanan, kebersihan, dan kesiapan peralatan pemeriksaan di ruang Radiologi RSUD Aeramo?"
            )
            else -> q.copy(id = "rad_${q.targetPoint}")
        }
    }

    fun getQuestionsForService(serviceKey: ServiceKey): List<SurveyQuestionItem> {
        return when (serviceKey) {
            ServiceKey.RAWAT_INAP -> rawatInapQuestions
            ServiceKey.RAWAT_JALAN -> rawatJalanQuestions
            ServiceKey.IGD -> igdQuestions
            ServiceKey.KEBIDANAN -> kebidananQuestions
            ServiceKey.FARMASI -> farmasiQuestions
            ServiceKey.LABORATORIUM -> labQuestions
            ServiceKey.RADIOLOGI -> radiologiQuestions
            ServiceKey.LAINNYA -> fullNineAspectQuestions
        }
    }

    fun computeMetrics(
        questions: List<SurveyQuestionItem>,
        answers: Map<String, Int>
    ): ComputedSurveyMetrics {
        val groups = mutableMapOf<String, MutableList<Int>>()
        for (i in 1..9) {
            groups["q$i"] = mutableListOf()
        }

        val activeValidScores = mutableListOf<Int>()
        questions.forEach { q ->
            val score = answers[q.id]
            if (score != null && score in 1..4) {
                activeValidScores.add(score)
                val target = q.targetPoint.lowercase().takeIf { it in groups } ?: "q1"
                groups[target]?.add(score)
            }
        }

        val pointAverages = groups.mapValues { (_, list) ->
            if (list.isEmpty()) 0.0
            else ((list.sum().toDouble() / list.size) * 100.0).roundToInt() / 100.0
        }

        if (activeValidScores.isEmpty()) {
            return ComputedSurveyMetrics(
                pointAverages = pointAverages,
                averageScore = 0.0,
                ikmScore = 0.0,
                mutuLayanan = "Belum Dinilai"
            )
        }

        val avg = ((activeValidScores.sum().toDouble() / activeValidScores.size) * 100.0).roundToInt() / 100.0
        val ikm = (((avg / 4.0) * 100.0) * 100.0).roundToInt() / 100.0
        val mutu = computeIkmMutu(ikm)
        return ComputedSurveyMetrics(
            pointAverages = pointAverages,
            averageScore = avg,
            ikmScore = ikm,
            mutuLayanan = mutu
        )
    }

    fun computeIkmMutu(ikmScore: Double): String {
        return when {
            ikmScore >= 88.31 -> "Sangat Baik (A)"
            ikmScore >= 76.61 -> "Baik (B)"
            ikmScore >= 65.0 -> "Cukup (C)"
            else -> "Kurang Baik (D)"
        }
    }
}
