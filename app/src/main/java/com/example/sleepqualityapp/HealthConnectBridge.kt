package com.example.sleepqualityapp

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HealthConnectBridge(context: Context) {

    interface ResultListener {
        fun onResult(sleepHours: Float, avgHeartRate: Int)
    }

    private val client: HealthConnectClient = HealthConnectClient.getOrCreate(context.applicationContext)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun createPermissionContract() = PermissionController.createRequestPermissionResultContract()

    fun requestPermissions(activity: Activity, launcher: ActivityResultLauncher<Set<String>>) {
        try {
            val permissions = setOf(
                HealthPermission.getReadPermission(SleepSessionRecord::class),
                HealthPermission.getReadPermission(HeartRateRecord::class)
            )
            launcher.launch(permissions)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmName("readLastNightDataLambda")
    fun readLastNightData(callback: (sleepHours: Float, avgHeartRate: Int) -> Unit) {
        scope.launch {
            var sleepHours = 0f
            var avgHeartRate = 0
            try {
                val zone = ZoneId.systemDefault()
                val start = LocalDateTime.now(zone)
                    .minusDays(1)
                    .withHour(18)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0)
                    .atZone(zone)
                    .toInstant()
                val end = LocalDateTime.now(zone)
                    .withHour(12)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0)
                    .atZone(zone)
                    .toInstant()
                val filter = TimeRangeFilter.between(start, end)

                val sleepResponse = client.readRecords(
                    ReadRecordsRequest(
                        recordType = SleepSessionRecord::class,
                        timeRangeFilter = filter
                    )
                )
                sleepHours = sleepResponse.records.sumOf { session ->
                    Duration.between(session.startTime, session.endTime).toNanos().toDouble()
                }.toFloat() / 3_600_000_000_000.0f

                val hrResponse = client.readRecords(
                    ReadRecordsRequest(
                        recordType = HeartRateRecord::class,
                        timeRangeFilter = filter
                    )
                )
                val samples = hrResponse.records.flatMap { it.samples }
                if (samples.isNotEmpty()) {
                    avgHeartRate = samples.map { it.beatsPerMinute.toInt() }.average().toInt()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                sleepHours = 0f
                avgHeartRate = 0
            }
            mainHandler.post {
                callback(sleepHours, avgHeartRate)
            }
        }
    }

    fun readLastNightData(listener: ResultListener) {
        readLastNightData { sleepHours, avgHeartRate ->
            listener.onResult(sleepHours, avgHeartRate)
        }
    }
}
