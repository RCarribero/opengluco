package com.example.opengluco.wear.ui.settings

import com.example.opengluco.wear.ui.theme.ClinicalHighAmber
import com.example.opengluco.wear.ui.theme.ClinicalLowCoral
import com.example.opengluco.wear.ui.theme.ClinicalMint
import com.example.opengluco.wear.ui.theme.ClinicalUrgentCrimson
import com.example.opengluco.wear.ui.theme.ClinicalVeryHighOrange
import com.example.opengluco.wear.ui.theme.getClinicalStatusColor
import com.example.opengluco.wear.ui.theme.getGlucoseStatusColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WearSettingsAndDashboardContractTest {

    @Test
    fun testClinicalStatusColorThresholds() {
        // Urgent low: <= 55
        assertEquals(ClinicalUrgentCrimson, getClinicalStatusColor(55.0))
        assertEquals(ClinicalUrgentCrimson, getClinicalStatusColor(40.0))

        // Low: 56..69
        assertEquals(ClinicalLowCoral, getClinicalStatusColor(56.0))
        assertEquals(ClinicalLowCoral, getClinicalStatusColor(69.0))

        // Normal in range: 70..180
        assertEquals(ClinicalMint, getClinicalStatusColor(70.0))
        assertEquals(ClinicalMint, getClinicalStatusColor(120.0))
        assertEquals(ClinicalMint, getClinicalStatusColor(180.0))

        // High: 181..249
        assertEquals(ClinicalHighAmber, getClinicalStatusColor(181.0))
        assertEquals(ClinicalHighAmber, getClinicalStatusColor(249.0))

        // Very high: >= 250
        assertEquals(ClinicalVeryHighOrange, getClinicalStatusColor(250.0))
        assertEquals(ClinicalVeryHighOrange, getClinicalStatusColor(350.0))

        // Alias parity
        assertEquals(getClinicalStatusColor(110.0), getGlucoseStatusColor(110.0))
    }

    @Test
    fun testLegalDisclaimerTextsNonEmptyAndFormatted() {
        assertTrue(WearLegalTexts.PASSIVE_FOOTER.isNotBlank())
        assertTrue(WearLegalTexts.MEDICAL_TITLE.isNotBlank())
        assertTrue(WearLegalTexts.MEDICAL_CONTENT.isNotBlank())
        assertTrue(WearLegalTexts.TRADEMARK_TITLE.isNotBlank())
        assertTrue(WearLegalTexts.TRADEMARK_CONTENT.isNotBlank())
        assertTrue(WearLegalTexts.GDPR_TITLE.isNotBlank())
        assertTrue(WearLegalTexts.GDPR_CONTENT.isNotBlank())
        assertTrue(WearLegalTexts.DELETE_CONFIRM_TITLE.isNotBlank())
        assertTrue(WearLegalTexts.DELETE_CONFIRM_BODY.isNotBlank())

        // No placeholder tokens left in strings
        assertFalse(WearLegalTexts.PASSIVE_FOOTER.contains("TODO"))
        assertFalse(WearLegalTexts.MEDICAL_CONTENT.contains("TODO"))
        assertFalse(WearLegalTexts.TRADEMARK_CONTENT.contains("TODO"))
        assertFalse(WearLegalTexts.GDPR_CONTENT.contains("TODO"))
        assertFalse(WearLegalTexts.DELETE_CONFIRM_BODY.contains("TODO"))
    }

    @Test
    fun testWearManifest_complicationAndTileContractsAreValid() {
        val manifestFile = java.io.File("src/main/AndroidManifest.xml")
        val content = manifestFile.readText()

        // Accion oficial obligatoria para que Wear OS muestre la complicacion en el selector de esferas
        assertTrue(
            "GlucoseComplicationService must declare ACTION_COMPLICATION_UPDATE_REQUEST",
            content.contains("android.support.wearable.complications.ACTION_COMPLICATION_UPDATE_REQUEST")
        )
        assertFalse(
            "Must not use nonexistent BIND_COMPLICATION_DATA_SOURCE action",
            content.contains("BIND_COMPLICATION_DATA_SOURCE")
        )
        assertTrue(
            "Complication must support SHORT_TEXT, RANGED_VALUE and LONG_TEXT",
            content.contains("SHORT_TEXT,RANGED_VALUE,LONG_TEXT")
        )
        assertTrue(
            "Complication must declare icon drawable for watch face picker",
            content.contains("android:icon=\"@drawable/ic_complication_glucose\"")
        )
        assertTrue(
            "GlucoseTileService must declare BIND_TILE_PROVIDER action",
            content.contains("androidx.wear.tiles.action.BIND_TILE_PROVIDER")
        )
        assertFalse(
            "Must not declare nonexistent BIND_LISTENER_INTENT permission",
            content.contains("BIND_LISTENER_INTENT")
        )
    }

    @Test
    fun testWearOtaReceiver_usesReceiveFileAndAvoidsExtendedIconsBloat() {
        val listenerFile = java.io.File("src/main/java/com/example/opengluco/wear/service/WearAuthMessageListenerService.kt")
        val listenerContent = listenerFile.readText()
        assertTrue(
            "WearAuthMessageListenerService must delegate APK transfer to ChannelClient.receiveFile",
            listenerContent.contains("channelClient.receiveFile(")
        )
        assertTrue(
            "WearAuthMessageListenerService must verify received APK in onInputClosed",
            listenerContent.contains("override fun onInputClosed(") &&
                listenerContent.contains("WearApkInstaller.verifyReceivedApkFile(")
        )

        val gradleFile = java.io.File("build.gradle.kts")
        val gradleContent = gradleFile.readText()
        assertFalse(
            "app-wear must not pull in full material-icons-extended (~35 MB DEX bloat for Bluetooth OTA)",
            gradleContent.contains("material-icons-extended")
        )
        assertTrue(
            "app-wear must enable compressed DEX packaging for compact Bluetooth OTA transfer",
            gradleContent.contains("useLegacyPackaging = true")
        )

        val settingsContent = java.io.File("src/main/java/com/example/opengluco/wear/ui/settings/WearSettingsScreen.kt").readText()
        assertTrue(
            "WearSettingsScreen must expose 'Buscar actualización' button",
            settingsContent.contains("Buscar actualización") && settingsContent.contains("MODE_CHECK_AND_UPDATE")
        )

        val installerContent = java.io.File("src/main/java/com/example/opengluco/wear/updater/WearApkInstaller.kt").readText()
        assertTrue(
            "WearApkInstaller must support direct HTTPS download and verification",
            installerContent.contains("downloadAndVerifyDirectApk(") && installerContent.contains("PATH_OTA_DIRECT_URL")
        )

        assertTrue(
            "WearAuthMessageListenerService must advertise DIRECT_HTTPS and handle PATH_OTA_DIRECT_URL",
            listenerContent.contains("DIRECT_HTTPS") && listenerContent.contains("PATH_OTA_DIRECT_URL")
        )
    }

    @Test
    fun testComplication_usesOpenGlucoTitleAndDynamicClinicalBarColor() {
        val service = com.example.opengluco.wear.complication.GlucoseComplicationService.Companion
        assertEquals("OpenGluco", service.COMPLICATION_TITLE)
        assertEquals(service.COLOR_MUTED, service.resolveClinicalBarColorArgb(110.0, hasValidReading = false))
        assertEquals(service.COLOR_URGENT_LOW, service.resolveClinicalBarColorArgb(55.0))
        assertEquals(service.COLOR_LOW, service.resolveClinicalBarColorArgb(65.0))
        assertEquals(service.COLOR_MINT, service.resolveClinicalBarColorArgb(115.0))
        assertEquals(service.COLOR_HIGH, service.resolveClinicalBarColorArgb(210.0))
        assertEquals(service.COLOR_VERY_HIGH, service.resolveClinicalBarColorArgb(260.0))
    }
}
