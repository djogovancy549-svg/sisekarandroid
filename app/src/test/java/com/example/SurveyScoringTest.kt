package com.example

import com.example.data.ServiceKey
import com.example.data.SurveyCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class SurveyScoringTest {

    @Test
    fun rawatInapMetrics_groupsMultiQuestionPointsAndComputesIkm() {
        val questions = SurveyCatalog.getQuestionsForService(ServiceKey.RAWAT_INAP)
        val answers = questions.associate { q ->
            val score = when (q.id) {
                "ri_q1_kamar" -> 3
                "ri_q1_bersih" -> 4
                else -> 4
            }
            q.id to score
        }

        val metrics = SurveyCatalog.computeMetrics(questions, answers)
        assertEquals(3.5, metrics.pointAverages["q1"]!!, 0.001)
        assertEquals(4.0, metrics.pointAverages["q2"]!!, 0.001)
        assertEquals(3.91, metrics.averageScore, 0.01)
        assertEquals(97.75, metrics.ikmScore, 0.1)
        assertEquals("Sangat Baik (A)", metrics.mutuLayanan)
    }

    @Test
    fun igdMetrics_excludesUnusedPointFromAverage() {
        val questions = SurveyCatalog.getQuestionsForService(ServiceKey.IGD)
        val answers = questions.associate { it.id to 4 }

        val metrics = SurveyCatalog.computeMetrics(questions, answers)
        // IGD omits q4 (Biaya) so q4 must be 0.0 and must NOT drag down the 4.00 / 100.0 IKM average
        assertEquals(0.0, metrics.pointAverages["q4"]!!, 0.001)
        assertEquals(4.0, metrics.averageScore, 0.001)
        assertEquals(100.0, metrics.ikmScore, 0.001)
        assertEquals("Sangat Baik (A)", metrics.mutuLayanan)
    }

    @Test
    fun mapServiceTextToKey_mapsHospitalUnitStringsAccurately() {
        assertEquals(ServiceKey.RAWAT_INAP, SurveyCatalog.mapServiceTextToKey("Ruang Mawar Rawat Inap"))
        assertEquals(ServiceKey.RAWAT_JALAN, SurveyCatalog.mapServiceTextToKey("Poliklinik Penyakit Dalam"))
        assertEquals(ServiceKey.IGD, SurveyCatalog.mapServiceTextToKey("IGD 24 Jam"))
        assertEquals(ServiceKey.KEBIDANAN, SurveyCatalog.mapServiceTextToKey("Ruang Bersalin VK"))
        assertEquals(ServiceKey.FARMASI, SurveyCatalog.mapServiceTextToKey("Apotek Farmasi"))
        assertEquals(ServiceKey.LABORATORIUM, SurveyCatalog.mapServiceTextToKey("Laboratorium Klinik"))
        assertEquals(ServiceKey.RADIOLOGI, SurveyCatalog.mapServiceTextToKey("Radiologi"))
    }
}
