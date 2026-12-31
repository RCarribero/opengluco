package com.example.opengluco.mobile

import com.example.opengluco.core.data.ClinicalReportsCalculator
import com.example.opengluco.core.data.UserSettings
import com.example.opengluco.core.model.GlucoseMeasurement
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DataCoherenceAndThemeTest {

    @Test
    fun testDefaultTheme_isOledBlack() {
        val colorFile = File("src/main/java/com/example/opengluco/mobile/ui/theme/Color.kt")
        assertTrue("Color.kt must exist", colorFile.exists())
        val content = colorFile.readText()

        // Pure OLED black background
        assertTrue("DarkBackground must be 0xFF000000", content.contains("0xFF000000"))
        // Mint accent
        assertTrue("DarkMint must be 0xFF4ADE80", content.contains("0xFF4ADE80"))
        // Default palette must be DarkClinicalPalette
        assertTrue("Default LocalClinicalColors must be DarkClinicalPalette", content.contains("DarkClinicalPalette"))

        // UserSettings default isDarkMode must be true and sensorDurationDays must default to 15 (Libre Plus)
        val defaultSettings = UserSettings()
        assertTrue("Default theme must be Dark mode (isDarkMode = true)", defaultSettings.isDarkMode)
        assertEquals("Default sensor duration must be 15 days (Libre Plus)", 15, defaultSettings.sensorDurationDays)
    }

    @Test
    fun testOledDarkMode_isPreserved() {
        val colorFile = File("src/main/java/com/example/opengluco/mobile/ui/theme/Color.kt")
        val content = colorFile.readText()

        // Dark OLED black
        assertTrue("DarkBackground must be pure OLED black 0xFF000000", content.contains("0xFF000000"))
        // Dark in-range mint token
        assertTrue("DarkMint must be 0xFF4ADE80", content.contains("0xFF4ADE80"))
    }

    @Test
    fun testDataCoherence_singleDayDataInsufficientForWeek() {
        val oneDayReadings = listOf(
            GlucoseMeasurement(timestamp = "9/3/2026 10:00:00 AM", valueInMgPerDl = 110.0),
            GlucoseMeasurement(timestamp = "9/3/2026 11:00:00 AM", valueInMgPerDl = 120.0),
            GlucoseMeasurement(timestamp = "9/3/2026 12:00:00 PM", valueInMgPerDl = 115.0)
        )

        val availableDays = ClinicalReportsCalculator.calculateAvailableDays(oneDayReadings)
        assertEquals("Available days for single day data must be 1", 1, availableDays)

        val requestedPeriodDays = 7
        val isSufficient = availableDays >= requestedPeriodDays
        assertFalse("1 day of data must be insufficient for 7-day metrics", isSufficient)

        val notice = "No tienes todavía datos suficientes para leer las métricas de una semana. Se requieren al menos $requestedPeriodDays días de lecturas acumuladas (disponibles actualmente: $availableDays día)."
        assertTrue(notice.contains("No tienes todavía datos suficientes"))
        assertTrue(notice.contains("7 días"))
        assertTrue(notice.contains("1 día"))
    }

    @Test
    fun testDataCoherence_singleDayWithDiverseHoursInUsFormat_strictlyOneDay() {
        // Edge case that previously broke naive substring(0, 10): 9 AM, 10 AM, 2 PM on the same date
        val readings = listOf(
            GlucoseMeasurement(timestamp = "9/3/2026 8:30:00 AM", valueInMgPerDl = 95.0),
            GlucoseMeasurement(timestamp = "9/3/2026 9:15:00 AM", valueInMgPerDl = 110.0),
            GlucoseMeasurement(timestamp = "9/3/2026 10:00:00 AM", valueInMgPerDl = 125.0),
            GlucoseMeasurement(timestamp = "9/3/2026 2:45:00 PM", valueInMgPerDl = 130.0),
            GlucoseMeasurement(timestamp = "9/3/2026 11:59:00 PM", valueInMgPerDl = 105.0)
        )

        val days = ClinicalReportsCalculator.calculateAvailableDays(readings)
        assertEquals("Multiple hours across a single day must yield exactly 1 available day", 1, days)

        val dailyGraph = ClinicalReportsCalculator.calculateDailyGraph(readings)
        assertEquals("Must group all readings into exactly 1 day summary", 1, dailyGraph.days.size)
    }

    @Test
    fun testDataCoherence_twoDistinctDaysInUsFormat() {
        val readings = listOf(
            GlucoseMeasurement(timestamp = "9/3/2026 9:00:00 AM", valueInMgPerDl = 100.0),
            GlucoseMeasurement(timestamp = "9/3/2026 10:00:00 AM", valueInMgPerDl = 105.0),
            GlucoseMeasurement(timestamp = "9/4/2026 9:00:00 AM", valueInMgPerDl = 110.0),
            GlucoseMeasurement(timestamp = "9/4/2026 10:00:00 AM", valueInMgPerDl = 115.0)
        )

        val days = ClinicalReportsCalculator.calculateAvailableDays(readings)
        assertEquals("Two distinct calendar days must yield exactly 2 available days", 2, days)

        val dailyGraph = ClinicalReportsCalculator.calculateDailyGraph(readings)
        assertEquals("Must group into exactly 2 daily summaries", 2, dailyGraph.days.size)
    }

    @Test
    fun testTheme_clinicalStatusColorDefaultsToDark() {
        val inRangeColor = com.example.opengluco.mobile.ui.theme.getClinicalStatusColor(110.0)
        assertEquals("Default in-range status color must be DarkMint (0xFF4ADE80)", com.example.opengluco.mobile.ui.theme.DarkMint, inRangeColor)

        val lightInRangeColor = com.example.opengluco.mobile.ui.theme.getClinicalStatusColor(110.0, isDark = false)
        assertEquals("Light in-range status color must be LightMint (0xFF65A30D)", com.example.opengluco.mobile.ui.theme.LightMint, lightInRangeColor)
    }

    @Test
    fun testFiveLevelClinicalColors_andBackHandlerPresence() {
        val dark = com.example.opengluco.mobile.ui.theme.DarkClinicalPalette
        assertEquals(dark.urgentCrimson, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(55.0, colors = dark))
        assertEquals(dark.lowCoral, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(62.0, colors = dark))
        assertEquals(dark.mint, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(118.0, colors = dark))
        assertEquals(dark.highAmber, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(210.0, colors = dark))
        assertEquals(dark.highAmber, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(249.0, colors = dark))
        assertEquals(dark.veryHighOrange, com.example.opengluco.mobile.ui.theme.getGlucoseValueColor(250.0, colors = dark))

        val dashboardFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt")
        val content = dashboardFile.readText()
        assertTrue("MobileDashboardScreen must register BackHandler for Settings", content.contains("BackHandler(enabled = showSettingsScreen"))
        assertTrue("MobileDashboardScreen must register BackHandler for Reports", content.contains("BackHandler(enabled = showReportsScreen)"))
    }

    @Test
    fun testChartDefaultsTo8Hours_andUsesTenMinuteAggregation() {
        assertEquals(
            "DEFAULT_CHART_WINDOW_MS must be 10 minutes",
            10 * 60 * 1000L,
            com.example.opengluco.core.model.CgmCurveSmoother.DEFAULT_CHART_WINDOW_MS
        )
        val dashboardFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt")
        val content = dashboardFile.readText()
        assertTrue(
            "DashboardTimeframe must expose H8 (8h)",
            content.contains("H8(\"8h\", 8)")
        )
        assertTrue(
            "selectedChartTimeframe must default to DashboardTimeframe.H8",
            content.contains("selectedChartTimeframe by remember { mutableStateOf(DashboardTimeframe.H8) }")
        )
        assertTrue(
            "MobileGlucoseChart must default timeframe parameter to DashboardTimeframe.H8",
            content.contains("timeframe: DashboardTimeframe = DashboardTimeframe.H8")
        )
        assertTrue(
            "DashboardChartCard must include DashboardTimeframe.H8 in ascendingTimeframes",
            content.contains("DashboardTimeframe.H8,")
        )
        assertTrue(
            "MobileGlucoseChart must use aggregateByTimeWindow with 10-minute default window",
            content.contains("CgmCurveSmoother.aggregateByTimeWindow(") &&
                content.contains("CgmCurveSmoother.DEFAULT_CHART_WINDOW_MS")
        )
    }

    @Test
    fun testWearableListenerManifests_doNotUseInvalidBindListenerPermission() {
        val mobileManifest = File("src/main/AndroidManifest.xml").readText()
        val wearManifest = File("../app-wear/src/main/AndroidManifest.xml").readText()

        assertFalse(
            "app-mobile AndroidManifest must not declare nonexistent BIND_LISTENER_INTENT permission",
            mobileManifest.contains("BIND_LISTENER_INTENT")
        )
        assertFalse(
            "app-wear AndroidManifest must not declare nonexistent BIND_LISTENER_INTENT permission",
            wearManifest.contains("BIND_LISTENER_INTENT")
        )
        assertTrue(
            "app-wear AndroidManifest must declare CHANNEL_EVENT for OTA APK transfer",
            wearManifest.contains("com.google.android.gms.wearable.CHANNEL_EVENT")
        )
        assertTrue(
            "app-wear AndroidManifest must declare MESSAGE_RECEIVED for OTA ping/meta",
            wearManifest.contains("com.google.android.gms.wearable.MESSAGE_RECEIVED")
        )
    }

    @Test
    fun testWearOtaSender_waitsForWatchConfirmationWithoutPrematureClose() {
        val senderFile = File("src/main/java/com/example/opengluco/mobile/updater/WearApkUpdateSender.kt")
        assertTrue("WearApkUpdateSender.kt must exist", senderFile.exists())
        val content = senderFile.readText()

        assertTrue(
            "WearApkUpdateSender must register ChannelCallback to track clean remote close/disconnect",
            content.contains("registerChannelCallback(")
        )
        assertTrue(
            "WearApkUpdateSender must listen for PATH_OTA_STATUS confirmation from watch",
            content.contains("watchVerdict") && content.contains("PATH_OTA_STATUS")
        )
        assertTrue(
            "WearApkUpdateSender must only force-close channel on error or timeout",
            content.contains("if (shouldForceCloseChannel && openedChannel != null)")
        )
        assertFalse(
            "WearApkUpdateSender must not blindly delay 500ms and force-close the channel",
            content.contains("delay(500L)")
        )
        assertTrue(
            "WearApkUpdateSender must support lightweight direct HTTPS trigger via PATH_OTA_DIRECT_URL",
            content.contains("PATH_OTA_DIRECT_URL") && content.contains("triggerDirectWatchUpdate(")
        )
        val dialogFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/WearUpdateDialog.kt")
        val dialogContent = dialogFile.readText()
        assertTrue(
            "WearUpdateDialog must detect DIRECT_HTTPS capability and invoke triggerDirectWatchUpdate",
            dialogContent.contains("DIRECT_HTTPS") && dialogContent.contains("triggerDirectWatchUpdate(")
        )
    }

    @Test
    fun testDialogsAndPopups_noGenericAiPhrases() {
        val dashboardFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt")
        val dashboardContent = dashboardFile.readText()

        // Verify elimination of AI hallucinations like "pulsa el tick"
        assertFalse("Must not contain hallucinated 'pulsa el tick'", dashboardContent.contains("pulsa el tick"))
        assertFalse("Must not contain generic 'Sesión transferida con éxito'", dashboardContent.contains("Sesión transferida con éxito"))

        val qrScannerFile = File("src/main/java/com/example/opengluco/mobile/ui/qr/QrScannerScreen.kt")
        val qrScannerContent = qrScannerFile.readText()
        assertFalse("QrScannerScreen must not contain 'pulsa el tick'", qrScannerContent.contains("pulsa el tick"))
        assertTrue("QrScannerScreen must use professional 'Autorizar' button", qrScannerContent.contains("\"Autorizar\""))
        assertTrue("QrScannerScreen must accept userRegion parameter", qrScannerContent.contains("userRegion: String"))
        assertTrue(
            "QrScannerScreen must forward region directly to MobilePairingHelper.transferSessionToDevice",
            qrScannerContent.contains("MobilePairingHelper.transferSessionToDevice(") &&
                qrScannerContent.contains("region = userRegion")
        )
        assertFalse(
            "QrScannerScreen must not keep redundant wrapper private fun transferSessionToDevice",
            qrScannerContent.contains("private fun transferSessionToDevice(")
        )

        val mainActivityContent = File("src/main/java/com/example/opengluco/mobile/MainActivity.kt").readText()
        assertTrue(
            "MainActivity must pass userRegion from UserSettings into QrScannerScreen",
            mainActivityContent.contains("userRegion = settings?.region?.name")
        )

        val legalFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/LegalComplianceComponents.kt")
        val legalContent = legalFile.readText()
        assertFalse("Must not contain generic chatbot 'Aviso Médico Importante'", legalContent.contains("Aviso Médico Importante"))
        assertFalse("Must not use chatbot 'Entendido' button", legalContent.contains("\"Entendido\""))
        assertTrue("Must use clinical 'Descargo de Responsabilidad Médica'", legalContent.contains("Descargo de Responsabilidad Médica"))
        assertTrue("Must use professional 'Cerrar' button", legalContent.contains("\"Cerrar\""))

        val updateFile = File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/UpdateAvailableDialog.kt")
        val updateContent = updateFile.readText()
        assertTrue("UpdateAvailableDialog must use proper accent 'Descargando actualización'", updateContent.contains("Descargando actualización"))

        val alarmFile = File("src/main/java/com/example/opengluco/mobile/ui/settings/AlarmConfigSection.kt")
        val alarmContent = alarmFile.readText()
        assertFalse("AlarmCreationDialog must not use crude 'X' text for close button", alarmContent.contains("Text(\"X\""))
    }

    @Test
    fun testResponsiveFontCeiling_andNoFixedHeightActionButtons() {
        val themeFile = File("src/main/java/com/example/opengluco/mobile/ui/theme/Theme.kt")
        assertTrue("Theme.kt must exist", themeFile.exists())
        val themeContent = themeFile.readText()
        assertTrue(
            "LibreMobileTheme must cap LocalDensity fontScale via coerceIn(MIN_APP_FONT_SCALE, MAX_APP_FONT_SCALE)",
            themeContent.contains("coerceIn(MIN_APP_FONT_SCALE, MAX_APP_FONT_SCALE)") &&
                themeContent.contains("LocalDensity provides boundedDensity")
        )

        val responsiveComponents = File("src/main/java/com/example/opengluco/mobile/ui/components/ResponsiveClinicalComponents.kt")
        assertTrue("ResponsiveClinicalComponents.kt must exist", responsiveComponents.exists())

        val uiRoot = File("src/main/java/com/example/opengluco/mobile/ui")
        val fixedButtonRegex = Regex("""\.height\((48|50)\.dp\)""")
        val offendingFiles = uiRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { fixedButtonRegex.containsMatchIn(it.readText()) }
            .map { it.name }
            .toList()
        assertTrue(
            "No mobile UI file should hardcode .height(48.dp) or .height(50.dp) on action buttons, found in: $offendingFiles",
            offendingFiles.isEmpty()
        )
    }

    @Test
    fun testZeroEmojis_inModifiedMobileComponents() {
        val filesToCheck = listOf(
            File("src/main/java/com/example/opengluco/mobile/ui/theme/Color.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/theme/Theme.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/theme/ResponsiveLayout.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/components/ResponsiveClinicalComponents.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/reports/ReportsHubScreen.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/LegalComplianceComponents.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/UpdateAvailableDialog.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/ConfigurationDiagnosticsDialog.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/TargetRangeDialog.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/SensorDurationDialog.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/PatientSelectorComponents.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/MobileStatDetailModal.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/GlucoseEventNotes.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/WearUpdateDialog.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/dashboard/components/DataQualityStatusCard.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/auth/MobileLoginScreen.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/qr/QrScannerScreen.kt"),
            File("src/main/java/com/example/opengluco/mobile/ui/settings/AlarmConfigSection.kt")
        )

        for (file in filesToCheck) {
            assertTrue("${file.name} must exist", file.exists())
            val text = file.readText()
            var offset = 0
            while (offset < text.length) {
                val codePoint = text.codePointAt(offset)
                val isEmoji = (codePoint in 0x1F600..0x1F64F) ||
                        (codePoint in 0x1F300..0x1F5FF) ||
                        (codePoint in 0x1F680..0x1F6FF) ||
                        (codePoint in 0x1F700..0x1F77F) ||
                        (codePoint in 0x1F900..0x1F9FF) ||
                        (codePoint in 0x1FA70..0x1FAFF)
                assertFalse("File ${file.name} contains emoji at offset $offset with codepoint U+${codePoint.toString(16).uppercase()}", isEmoji)
                offset += Character.charCount(codePoint)
            }
        }
    }
}
