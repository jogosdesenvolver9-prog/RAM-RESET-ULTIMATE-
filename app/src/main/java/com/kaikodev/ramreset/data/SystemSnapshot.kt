package com.kaikodev.ramreset.data

enum class Pressure { NORMAL, MODERATE, HIGH, CRITICAL }

data class SystemSnapshot(
    val totalRam: Long,
    val availableRam: Long,
    val threshold: Long,
    val lowMemory: Boolean,
    val processPssKb: Int?,
    val javaHeapUsed: Long,
    val javaHeapMax: Long,
    val storageTotal: Long,
    val storageAvailable: Long,
    val cacheBytes: Long,
    val batteryPercent: Int?,
    val batteryTemperatureC: Float?,
    val thermalLabel: String,
    val swapTotal: Long?,
    val swapUsed: Long?,
    val timeMillis: Long,
    val deviceManufacturer: String = "—",
    val deviceModel: String = "—",
    val androidVersion: String = "—",
    val apiLevel: Int = 0,
    val securityPatch: String = "—",
    val cpuCores: Int = 0,
    val cpuAbi: String = "—",
    val batteryStatus: String = "Indisponível",
    val batteryHealth: String = "Indisponível",
    val batteryTechnology: String = "Indisponível",
    val networkType: String = "Indisponível",
    val networkMetered: Boolean = false
) {
    val estimatedUsed: Long
        get() = (totalRam - availableRam).coerceAtLeast(0L)

    val usedPercent: Int
        get() = if (totalRam <= 0L) 0
        else ((estimatedUsed * 100.0) / totalRam).toInt().coerceIn(0, 100)

    val pressure: Pressure
        get() = when {
            lowMemory -> Pressure.CRITICAL
            availableRam <= threshold -> Pressure.HIGH
            usedPercent >= 88 -> Pressure.MODERATE
            else -> Pressure.NORMAL
        }
}

data class ResetResult(
    val before: SystemSnapshot,
    val after: SystemSnapshot,
    val deletedCacheBytes: Long,
    val actions: List<String>,
    val limitations: List<String>
)
