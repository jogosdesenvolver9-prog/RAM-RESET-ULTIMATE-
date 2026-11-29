package com.kaikodev.ramreset.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Debug
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import java.io.File

class SystemRepository(private val context: Context) {
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager =
        context.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun readSnapshot(): SystemSnapshot {
        val memory = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memory)

        val processMemory = Debug.MemoryInfo()
        val pss = runCatching {
            Debug.getMemoryInfo(processMemory)
            processMemory.totalPss
        }.getOrNull()

        val runtime = Runtime.getRuntime()
        val dataStats = StatFs(Environment.getDataDirectory().absolutePath)
        val battery = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) {
            (level * 100 / scale).coerceIn(0, 100)
        } else null

        val rawTemperature = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val batteryTemperature = if (rawTemperature >= 0) rawTemperature / 10f else null

        val rawStatus = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryStatus = when (rawStatus) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Carregando"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Descarregando"
            BatteryManager.BATTERY_STATUS_FULL -> "Completa"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Não está carregando"
            else -> "Indisponível"
        }
        val batteryHealth = when (
            battery?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        ) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Boa"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Temperatura elevada"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Falha reportada"
            BatteryManager.BATTERY_HEALTH_COLD -> "Fria"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Sobretensão reportada"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Falha não especificada"
            else -> "Indisponível"
        }
        val batteryTechnology =
            battery?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }
                ?: "Não informada"

        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                when (powerManager.currentThermalStatus) {
                    PowerManager.THERMAL_STATUS_NONE -> "Normal"
                    PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
                    PowerManager.THERMAL_STATUS_MODERATE -> "Moderada"
                    PowerManager.THERMAL_STATUS_SEVERE -> "Alta"
                    PowerManager.THERMAL_STATUS_CRITICAL -> "Crítica"
                    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergência"
                    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Desligamento"
                    else -> "Indisponível"
                }
            }.getOrDefault("Indisponível")
        } else {
            "Não disponível nesta versão do Android"
        }

        val swap = readSwap()
        val network = readNetwork()
        val cacheSize = cacheDirectories().sumOf(::directoryBytes)

        return SystemSnapshot(
            totalRam = memory.totalMem,
            availableRam = memory.availMem,
            threshold = memory.threshold,
            lowMemory = memory.lowMemory,
            processPssKb = pss,
            javaHeapUsed = runtime.totalMemory() - runtime.freeMemory(),
            javaHeapMax = runtime.maxMemory(),
            storageTotal = dataStats.totalBytes,
            storageAvailable = dataStats.availableBytes,
            cacheBytes = cacheSize,
            batteryPercent = batteryPercent,
            batteryTemperatureC = batteryTemperature,
            thermalLabel = thermal,
            swapTotal = swap.first,
            swapUsed = swap.second,
            timeMillis = System.currentTimeMillis(),
            deviceManufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "—" },
            deviceModel = Build.MODEL.orEmpty().ifBlank { "—" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "—" },
            apiLevel = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH.orEmpty().ifBlank { "—" },
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "—",
            batteryStatus = batteryStatus,
            batteryHealth = batteryHealth,
            batteryTechnology = batteryTechnology,
            networkType = network.first,
            networkMetered = network.second
        )
    }

    /** Apaga apenas arquivos dos diretórios de cache pertencentes a este app. */
    fun clearOnlyOwnCache(): Long {
        val directories = cacheDirectories()
        val before = directories.sumOf(::directoryBytes)

        directories.forEach { directory ->
            runCatching {
                directory.listFiles()?.forEach { child ->
                    runCatching { child.deleteRecursively() }
                }
            }
        }

        val after = directories.sumOf(::directoryBytes)
        return (before - after).coerceAtLeast(0L)
    }

    private fun cacheDirectories(): List<File> =
        (listOf(context.cacheDir, context.codeCacheDir) +
            context.externalCacheDirs.filterNotNull())
            .distinctBy { it.absolutePath }

    private fun readNetwork(): Pair<String, Boolean> {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return "Indisponível" to false

        val type = runCatching {
            val network = manager.activeNetwork ?: return@runCatching "Sem conexão"
            val capabilities = manager.getNetworkCapabilities(network)
                ?: return@runCatching "Indisponível"
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Rede móvel"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "Outra conexão"
            }
        }.getOrDefault("Indisponível")

        val metered = runCatching { manager.isActiveNetworkMetered }.getOrDefault(false)
        return type to metered
    }

    private fun readSwap(): Pair<Long?, Long?> {
        val lines = runCatching { File("/proc/meminfo").readLines() }.getOrNull()
            ?: return null to null

        fun read(key: String): Long? {
            val value = lines.firstOrNull { it.startsWith("$key:") }
                ?.substringAfter(":")
                ?.trim()
                ?.substringBefore(" ")
                ?.toLongOrNull()
            return value?.times(1024L)
        }

        val total = read("SwapTotal")
        val free = read("SwapFree")
        return if (total != null && free != null) {
            total to (total - free).coerceAtLeast(0L)
        } else {
            null to null
        }
    }

    private fun directoryBytes(directory: File): Long {
        if (!directory.exists()) return 0L
        return runCatching {
            directory.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }.getOrDefault(0L)
    }
}
