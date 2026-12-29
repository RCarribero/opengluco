package com.example.opengluco.core.model

import org.junit.Assert.*
import org.junit.Test

class CgmCurveSmootherTest {

    @Test
    fun testSubsampleOneOfThree_smallListsPreserved() {
        val empty = emptyList<GlucoseMeasurement>()
        assertEquals(0, CgmCurveSmoother.subsampleOneOfThree(empty).size)

        val one = listOf(
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:00:00 AM")
        )
        val resOne = CgmCurveSmoother.subsampleOneOfThree(one)
        assertEquals(1, resOne.size)
        assertEquals(110.0, resOne[0].numericValue, 0.001)

        val two = listOf(
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 115.0, timestamp = "8/27/2026 10:01:00 AM")
        )
        val resTwo = CgmCurveSmoother.subsampleOneOfThree(two)
        assertEquals(2, resTwo.size)

        val three = listOf(
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 115.0, timestamp = "8/27/2026 10:01:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 120.0, timestamp = "8/27/2026 10:02:00 AM")
        )
        val resThree = CgmCurveSmoother.subsampleOneOfThree(three)
        assertEquals(3, resThree.size)
    }

    @Test
    fun testSubsampleOneOfThree_reducesReadingCountToOneOfThree() {
        val readings = (0..8).map { i ->
            GlucoseMeasurement(
                valueInMgPerDl = 100.0 + (i * 2.0),
                timestamp = "8/27/2026 10:0$i:00 AM"
            )
        }

        val subsampled = CgmCurveSmoother.subsampleOneOfThree(readings, useWeightedAverage = true)

        assertTrue(subsampled.size in 3..4)
        assertEquals(116.0, subsampled.last().numericValue, 0.001)
        assertEquals(readings.last().timestamp, subsampled.last().timestamp)
    }

    @Test
    fun testSubsampleOneOfThree_preservesExactLiveMeasurementAtTheTip() {
        val readings = listOf(
            GlucoseMeasurement(valueInMgPerDl = 95.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 98.0, timestamp = "8/27/2026 10:01:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 102.0, timestamp = "8/27/2026 10:02:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 105.0, timestamp = "8/27/2026 10:03:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:04:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 115.0, timestamp = "8/27/2026 10:05:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 120.0, timestamp = "8/27/2026 10:06:00 AM")
        )

        val subsampled = CgmCurveSmoother.subsampleOneOfThree(readings)

        val lastOriginal = readings.last()
        val lastSubsampled = subsampled.last()
        assertEquals(lastOriginal.numericValue, lastSubsampled.numericValue, 0.001)
        assertEquals(lastOriginal.timestamp, lastSubsampled.timestamp)
    }

    @Test
    fun testSubsampleOneOfThree_eliminatesMicroOscillationSpikes() {
        val noisyReadings = listOf(
            GlucoseMeasurement(valueInMgPerDl = 100.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 106.0, timestamp = "8/27/2026 10:01:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 99.0, timestamp = "8/27/2026 10:02:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 105.0, timestamp = "8/27/2026 10:03:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 98.0, timestamp = "8/27/2026 10:04:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 104.0, timestamp = "8/27/2026 10:05:00 AM")
        )

        val subsampled = CgmCurveSmoother.subsampleOneOfThree(noisyReadings, useWeightedAverage = true)

        assertEquals(102.75, subsampled.first().numericValue, 0.1)
        assertTrue(subsampled.size < noisyReadings.size)
    }

    @Test
    fun testCatmullRomSpline_generatesValidCurveSegments() {
        val points = listOf(
            Pair(0f, 100f),
            Pair(50f, 110f),
            Pair(100f, 120f),
            Pair(150f, 105f)
        )

        val segments = CgmCurveSmoother.computeCatmullRomSpline(points)
        assertEquals(3, segments.size)

        for (seg in segments) {
            assertTrue(seg.startX.isFinite())
            assertTrue(seg.startY.isFinite())
            assertTrue(seg.endX.isFinite())
            assertTrue(seg.endY.isFinite())
        }
    }

    @Test
    fun testCatmullRomSpline_floatArrayProducesIdenticalOutput() {
        val points = listOf(
            Pair(0f, 100f),
            Pair(50f, 110f),
            Pair(100f, 120f),
            Pair(150f, 105f)
        )
        val xs = floatArrayOf(0f, 50f, 100f, 150f)
        val ys = floatArrayOf(100f, 110f, 120f, 105f)

        val pairSegments = CgmCurveSmoother.computeCatmullRomSpline(points)
        val arraySegments = CgmCurveSmoother.computeCatmullRomSpline(xs, ys)

        assertEquals(pairSegments.size, arraySegments.size)
        for (i in pairSegments.indices) {
            assertEquals(pairSegments[i].startX, arraySegments[i].startX, 0.0001f)
            assertEquals(pairSegments[i].startY, arraySegments[i].startY, 0.0001f)
            assertEquals(pairSegments[i].cp1X, arraySegments[i].cp1X, 0.0001f)
            assertEquals(pairSegments[i].cp1Y, arraySegments[i].cp1Y, 0.0001f)
            assertEquals(pairSegments[i].cp2X, arraySegments[i].cp2X, 0.0001f)
            assertEquals(pairSegments[i].cp2Y, arraySegments[i].cp2Y, 0.0001f)
            assertEquals(pairSegments[i].endX, arraySegments[i].endX, 0.0001f)
            assertEquals(pairSegments[i].endY, arraySegments[i].endY, 0.0001f)
        }
    }

    @Test
    fun testAggregateByTimeWindow_defaultsToTenMinuteClockBucketsAndRemovesSawtooth() {
        assertEquals(10 * 60 * 1000L, CgmCurveSmoother.DEFAULT_CHART_WINDOW_MS)

        val readings = listOf(
            // Slot 10:00..10:09 -> media = (110 + 118 + 111 + 117) / 4 = 114.0
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 118.0, timestamp = "8/27/2026 10:03:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 111.0, timestamp = "8/27/2026 10:06:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 117.0, timestamp = "8/27/2026 10:09:00 AM"),
            // Slot 10:10..10:19 -> media = (120 + 128 + 124) / 3 = 124.0
            GlucoseMeasurement(valueInMgPerDl = 120.0, timestamp = "8/27/2026 10:10:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 128.0, timestamp = "8/27/2026 10:15:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 124.0, timestamp = "8/27/2026 10:19:00 AM"),
            // Slot 10:20..10:29 -> media = (130 + 136 + 133) / 3 = 133.0, ultima en vivo = 133.0 (o 139.0)
            GlucoseMeasurement(valueInMgPerDl = 130.0, timestamp = "8/27/2026 10:20:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 136.0, timestamp = "8/27/2026 10:24:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 139.0, timestamp = "8/27/2026 10:28:00 AM")
        )

        val aggExactTip = CgmCurveSmoother.aggregateByTimeWindow(readings, preserveLatestExact = true)
        assertEquals(3, aggExactTip.size)
        assertEquals(114.0, aggExactTip[0].numericValue, 0.001)
        assertEquals("8/27/2026 10:09:00 AM", aggExactTip[0].timestamp)
        assertEquals(124.0, aggExactTip[1].numericValue, 0.001)
        assertEquals("8/27/2026 10:19:00 AM", aggExactTip[1].timestamp)
        assertEquals(139.0, aggExactTip[2].numericValue, 0.001)
        assertEquals("8/27/2026 10:28:00 AM", aggExactTip[2].timestamp)

        val aggMeanTip = CgmCurveSmoother.aggregateByTimeWindow(readings, preserveLatestExact = false)
        assertEquals(3, aggMeanTip.size)
        assertEquals(114.0, aggMeanTip[0].numericValue, 0.001)
        assertEquals(124.0, aggMeanTip[1].numericValue, 0.001)
        assertEquals((130.0 + 136.0 + 139.0) / 3.0, aggMeanTip[2].numericValue, 0.001)
    }

    @Test
    fun testAggregateByTimeWindow_averagesCustomThreeMinuteClockBuckets() {
        val readings = listOf(
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 116.0, timestamp = "8/27/2026 10:01:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 110.0, timestamp = "8/27/2026 10:02:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 112.0, timestamp = "8/27/2026 10:03:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 118.0, timestamp = "8/27/2026 10:04:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 112.0, timestamp = "8/27/2026 10:05:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 114.0, timestamp = "8/27/2026 10:06:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 120.0, timestamp = "8/27/2026 10:07:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 115.0, timestamp = "8/27/2026 10:08:00 AM")
        )

        val aggExactTip = CgmCurveSmoother.aggregateByTimeWindow(
            readings = readings,
            windowMs = 3 * 60 * 1000L,
            preserveLatestExact = true
        )
        assertEquals(3, aggExactTip.size)
        assertEquals(112.0, aggExactTip[0].numericValue, 0.001)
        assertEquals("8/27/2026 10:02:00 AM", aggExactTip[0].timestamp)
        assertEquals(114.0, aggExactTip[1].numericValue, 0.001)
        assertEquals("8/27/2026 10:05:00 AM", aggExactTip[1].timestamp)
        assertEquals(115.0, aggExactTip[2].numericValue, 0.001)
        assertEquals("8/27/2026 10:08:00 AM", aggExactTip[2].timestamp)

        val aggMeanTip = CgmCurveSmoother.aggregateByTimeWindow(
            readings = readings,
            windowMs = 3 * 60 * 1000L,
            preserveLatestExact = false
        )
        assertEquals(3, aggMeanTip.size)
        assertEquals(112.0, aggMeanTip[0].numericValue, 0.001)
        assertEquals(114.0, aggMeanTip[1].numericValue, 0.001)
        assertEquals((114.0 + 120.0 + 115.0) / 3.0, aggMeanTip[2].numericValue, 0.001)
        assertEquals("8/27/2026 10:08:00 AM", aggMeanTip[2].timestamp)
    }

    @Test
    fun testAggregateByTimeWindow_preservesSparseReadings() {
        val sparse = listOf(
            GlucoseMeasurement(valueInMgPerDl = 100.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 128.0, timestamp = "8/27/2026 10:15:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 112.0, timestamp = "8/27/2026 10:30:00 AM")
        )

        val agg = CgmCurveSmoother.aggregateByTimeWindow(sparse)
        assertEquals(3, agg.size)
        assertEquals(100.0, agg[0].numericValue, 0.001)
        assertEquals(128.0, agg[1].numericValue, 0.001)
        assertEquals(112.0, agg[2].numericValue, 0.001)
    }

    @Test
    fun testAggregateByTimeWindow_deduplicatesAndHandlesTwoPointsInSameSlot() {
        val duplicatesAndTwoInSlot = listOf(
            GlucoseMeasurement(valueInMgPerDl = 105.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 107.0, timestamp = "8/27/2026 10:00:00 AM"),
            GlucoseMeasurement(valueInMgPerDl = 111.0, timestamp = "8/27/2026 10:01:00 AM")
        )

        val agg = CgmCurveSmoother.aggregateByTimeWindow(duplicatesAndTwoInSlot)
        assertEquals(2, agg.size)
        assertEquals(107.0, agg[0].numericValue, 0.001)
        assertEquals("8/27/2026 10:00:00 AM", agg[0].timestamp)
        assertEquals(111.0, agg[1].numericValue, 0.001)
        assertEquals("8/27/2026 10:01:00 AM", agg[1].timestamp)
    }
}
