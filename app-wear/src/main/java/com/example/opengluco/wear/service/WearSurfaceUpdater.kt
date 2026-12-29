package com.example.opengluco.wear.service

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.opengluco.core.data.OpenGlucoRepository
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.data.UserSettings
import com.example.opengluco.core.model.GlucoseMeasurement
import com.example.opengluco.core.model.withCustomDuration
import com.example.opengluco.wear.complication.GlucoseComplicationService
import com.example.opengluco.wear.tile.GlucoseTileService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

data class WearLiveSnapshot(
    val settings: UserSettings,
    val measurement: GlucoseMeasurement?,
    val isSensorActive: Boolean
)

/**
 * Coordinador central para mantener actualizados en segundo plano la Complicacion de esfera
 * y el Mosaico (Tile) de OpenGluco Wear sin bloquear el hilo principal.
 */
object WearSurfaceUpdater {

    private const val TAG = "WearSurfaceUpdater"
    private const val WORK_NAME_PERIODIC_SYNC = "opengluco_wear_glucose_sync"
    private const val MIN_NETWORK_REFRESH_AGE_MS = 90_000L
    private const val NETWORK_FETCH_TIMEOUT_MS = 8_000L

    /**
     * Devuelve la lectura mas reciente. Si la lectura local supera los 90 segundos de antiguedad
     * (o se solicita [forceNetwork]) y existe sesion activa, realiza una consulta ligera a red
     * acotada a 8 s para entregar datos en vivo a la Complicacion y al Mosaico.
     */
    suspend fun fetchLatestOrCached(
        context: Context,
        forceNetwork: Boolean = false
    ): WearLiveSnapshot = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val prefs = UserPreferencesRepository(appContext)
        val settings = try {
            prefs.userSettingsFlow.first()
        } catch (_: Exception) {
            UserSettings()
        }

        var localLatest = try {
            prefs.localDatabase.getLatestReading(settings.selectedPatientId)
                ?: prefs.localDatabase.getLatestReading(null)
        } catch (_: Exception) {
            null
        }
        var cachedSensor = try {
            val raw = prefs.getCachedSensorSync(settings.selectedPatientId)
                ?: prefs.getCachedSensorSync(null)
            raw.withCustomDuration(settings.sensorDurationDays.takeIf { it > 0 })
        } catch (_: Exception) {
            null
        }

        val hasSession = settings.token.isNotBlank() && settings.userId.isNotBlank()
        val nowMs = System.currentTimeMillis()
        val localEpoch = localLatest?.getEpochMillis() ?: 0L
        val ageMs = if (localEpoch > 0L) (nowMs - localEpoch).coerceAtLeast(0L) else Long.MAX_VALUE
        val shouldFetch = hasSession && (forceNetwork || localLatest == null || ageMs >= MIN_NETWORK_REFRESH_AGE_MS)

        if (shouldFetch) {
            val fetched = withTimeoutOrNull(NETWORK_FETCH_TIMEOUT_MS) {
                try {
                    val repo = OpenGlucoRepository(settings.region)
                    repo.setSession(settings.token, settings.userId)
                    val connections = repo.getConnections().getOrNull().orEmpty()
                    if (connections.isEmpty()) return@withTimeoutOrNull null

                    val patient = connections.find { it.patientId == settings.selectedPatientId }
                        ?: connections.first()
                    var latest = patient.effectiveMeasurement
                    var rawSensor = patient.sensor?.takeIf { it.isValid }

                    if (latest == null) {
                        val graph = repo.getPatientGraph(patient.patientId).getOrNull()
                        val graphData = graph?.graphData.orEmpty()
                        if (graphData.isNotEmpty()) {
                            prefs.saveHistoricalReadings(graphData, patient.patientId)
                            latest = graphData.lastOrNull()
                        }
                        if (graph != null && rawSensor == null) {
                            rawSensor = graph.resolvedSensor
                        }
                    } else {
                        prefs.saveHistoricalReadings(listOf(latest), patient.patientId)
                    }

                    if (latest != null) {
                        prefs.saveLastMeasurement(
                            value = latest.numericValue,
                            trend = latest.trendArrow ?: 3,
                            timestamp = latest.timestamp ?: ""
                        )
                    }
                    prefs.saveCachedPatientName(patient.patientId, patient.fullName)
                    if (rawSensor != null && rawSensor.isValid) {
                        prefs.saveCachedSensor(patient.patientId, rawSensor)
                    }

                    val resolvedSensor = rawSensor.withCustomDuration(settings.sensorDurationDays.takeIf { it > 0 })
                    latest to resolvedSensor
                } catch (e: Exception) {
                    Log.w(TAG, "Refresco ligero Wear omitido (se usa cache local): ${e.message}")
                    null
                }
            }
            if (fetched != null) {
                if (fetched.first != null) localLatest = fetched.first
                if (fetched.second != null) cachedSensor = fetched.second
            }
        }

        val isSensorActive = when {
            cachedSensor != null -> (cachedSensor.getRemainingDays() ?: 0) > 0 && cachedSensor.isSensorActive != false
            localLatest != null -> !localLatest.isStale()
            else -> false
        }

        WearLiveSnapshot(
            settings = settings,
            measurement = localLatest,
            isSensorActive = isSensorActive
        )
    }

    /**
     * Notifica al sistema Wear OS para refrescar inmediatamente todas las complicaciones activas
     * y el Mosaico (Tile) cuando llegan datos nuevos.
     */
    fun requestAllSurfaceUpdates(context: Context) {
        val appContext = context.applicationContext
        try {
            val componentName = ComponentName(appContext, GlucoseComplicationService::class.java)
            ComplicationDataSourceUpdateRequester.create(appContext, componentName).requestUpdateAll()
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo solicitar refresco de complicacion: ${e.message}")
        }
        try {
            TileService.getUpdater(appContext).requestUpdate(GlucoseTileService::class.java)
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo solicitar refresco de mosaico: ${e.message}")
        }
    }

    /**
     * Programa la sincronizacion periodica en segundo plano (cada 15 min) como respaldo
     * al ciclo automatico de complicaciones de Wear OS (5 min).
     */
    fun ensurePeriodicSyncScheduled(context: Context) {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val workRequest = PeriodicWorkRequestBuilder<WearGlucoseSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME_PERIODIC_SYNC,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo programar WearGlucoseSyncWorker: ${e.message}")
        }
    }
}
