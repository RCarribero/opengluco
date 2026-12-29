package com.example.opengluco.wear.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.opengluco.core.data.AlarmEvaluator
import com.example.opengluco.core.data.AlarmRepository
import com.example.opengluco.core.data.OpenGlucoRepository
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.model.withCustomDuration
import com.example.opengluco.wear.notification.WearAlarmNotificationHelper
import kotlinx.coroutines.flow.first

/**
 * Worker periodico para sincronizacion de glucosa y evaluacion de alarmas en Wear OS.
 * Se ejecuta cada 15 minutos (minimo de WorkManager) en background.
 */
class WearGlucoseSyncWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefsRepo = UserPreferencesRepository(context)
        val settings = prefsRepo.userSettingsFlow.first()

        if (settings.token.isBlank() || settings.userId.isBlank()) {
            return Result.success()
        }

        val repository = OpenGlucoRepository(settings.region)
        repository.setSession(settings.token, settings.userId)

        val connectionsRes = repository.getConnections()
        val patients = connectionsRes.getOrNull().orEmpty()

        if (patients.isNotEmpty()) {
            val patient = patients.find { it.patientId == settings.selectedPatientId } ?: patients.first()
            val graphRes = repository.getPatientGraph(patient.patientId)
            val history = graphRes.getOrNull()?.graphData.orEmpty()
            if (history.isNotEmpty()) {
                prefsRepo.saveHistoricalReadings(history, patient.patientId)
            }
            val latest = patient.effectiveMeasurement ?: history.lastOrNull()
            val graphObj = graphRes.getOrNull()
            val rawSensor = if (graphObj != null) graphObj.resolvedSensor else patient.sensor?.takeIf { it.isValid }
            val customDuration = settings.sensorDurationDays.takeIf { it > 0 }
            val resolvedSensor = rawSensor.withCustomDuration(customDuration)
            val isSensorActive = resolvedSensor != null && (resolvedSensor.getRemainingDays() ?: 0) > 0 && resolvedSensor.isSensorActive != false
            val isStale = latest == null || latest.isStale() || !isSensorActive

            latest?.let {
                val value = it.numericValue
                prefsRepo.saveLastMeasurement(
                    value = value,
                    trend = it.trendArrow ?: 3,
                    timestamp = it.timestamp ?: ""
                )

                // Actualizar Complicaciones activas en la esfera y el Mosaico (Tile)
                WearSurfaceUpdater.requestAllSurfaceUpdates(context)

                // Evaluacion de alarmas con el nuevo sistema multi-nivel (inhibido si es obsoleta o sin sensor activo)
                if (!isStale && settings.hapticAlertsEnabled) {
                    val alarmRepo = AlarmRepository(context)
                    val alarms = alarmRepo.getAllAlarms()
                    val timestamps = alarmRepo.getLastFiredTimestamps()

                    val result = AlarmEvaluator.evaluate(
                        currentValueMgDl = value,
                        alarms = alarms,
                        lastFiredTimestamps = timestamps
                    )

                    val triggered = result.triggeredAlarm
                    if (triggered != null) {
                        WearAlarmNotificationHelper.triggerAlarmBySeverity(
                            context = context,
                            alarm = triggered,
                            glucoseValueMgDl = value,
                            trendArrow = it.trendSymbol
                        )
                        alarmRepo.recordAlarmFired(triggered.id)
                    }
                }
            }
        }

        return Result.success()
    }
}
