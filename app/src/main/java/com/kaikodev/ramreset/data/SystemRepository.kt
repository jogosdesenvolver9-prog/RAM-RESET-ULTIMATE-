package com.kaikodev.ramreset.data
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Debug
import android.os.PowerManager
import android.os.StatFs
import java.io.File

class SystemRepository(private val context:Context){
 private val activityManager=context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
 private val powerManager=context.getSystemService(Context.POWER_SERVICE) as PowerManager
 fun readSnapshot():SystemSnapshot{
  val memory=ActivityManager.MemoryInfo();activityManager.getMemoryInfo(memory)
  val processMemory=Debug.MemoryInfo()
  val pss=runCatching{Debug.getMemoryInfo(processMemory);processMemory.totalPss}.getOrNull()
  val runtime=Runtime.getRuntime();val stat=StatFs(context.filesDir.absolutePath)
  val battery=context.registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  val level=battery?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1)?:-1
  val scale=battery?.getIntExtra(BatteryManager.EXTRA_SCALE,-1)?:-1
  val pct=if(level>=0&&scale>0) level*100/scale else null
  val temp=battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1)?:-1
  val swap=readSwap()
  val thermal=if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q) runCatching{
   when(powerManager.currentThermalStatus){
    PowerManager.THERMAL_STATUS_NONE->"Normal";PowerManager.THERMAL_STATUS_LIGHT->"Leve"
    PowerManager.THERMAL_STATUS_MODERATE->"Moderada";PowerManager.THERMAL_STATUS_SEVERE->"Alta"
    PowerManager.THERMAL_STATUS_CRITICAL->"Crítica";PowerManager.THERMAL_STATUS_EMERGENCY->"Emergência"
    PowerManager.THERMAL_STATUS_SHUTDOWN->"Desligamento";else->"Indisponível"
   }
  }.getOrDefault("Indisponível") else "Não disponível nesta versão do Android"
  return SystemSnapshot(memory.totalMem,memory.availMem,memory.threshold,memory.lowMemory,pss,
   runtime.totalMemory()-runtime.freeMemory(),runtime.maxMemory(),stat.totalBytes,stat.availableBytes,
   directoryBytes(context.cacheDir),pct,if(temp>=0)temp/10f else null,thermal,swap.first,swap.second,System.currentTimeMillis())
 }
 fun clearOnlyOwnCache():Long{
  val before=directoryBytes(context.cacheDir)
  context.cacheDir.listFiles()?.forEach{runCatching{it.deleteRecursively()}}
  context.externalCacheDir?.listFiles()?.forEach{runCatching{it.deleteRecursively()}}
  return before
 }
 private fun readSwap():Pair<Long?,Long?>{
  val lines=runCatching{File("/proc/meminfo").readLines()}.getOrNull()?:return null to null
  fun read(key:String):Long?=lines.firstOrNull{it.startsWith("$key:")}?.substringAfter(":")?.trim()?.substringBefore(" ")?.toLongOrNull()?.times(1024)
  val total=read("SwapTotal");val free=read("SwapFree")
  return if(total!=null&&free!=null) total to (total-free).coerceAtLeast(0L) else null to null
 }
 private fun directoryBytes(file:File):Long=if(!file.exists())0L else file.walkTopDown().filter{it.isFile}.sumOf{it.length()}
}
