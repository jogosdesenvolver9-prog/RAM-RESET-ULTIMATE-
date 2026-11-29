package com.kaikodev.ramreset.data
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
data class HistoryEntry(val time:Long,val availableBefore:Long,val availableAfter:Long,val cacheDeleted:Long,val pressure:String)
class HistoryStore(context:Context){
 private val prefs=context.getSharedPreferences("ram_reset_history",Context.MODE_PRIVATE)
 fun load():List<HistoryEntry>{
  val raw=prefs.getString("items","[]")?:"[]"
  return runCatching{val a=JSONArray(raw);(0 until a.length()).map{i->val o=a.getJSONObject(i)
   HistoryEntry(o.getLong("time"),o.getLong("before"),o.getLong("after"),o.getLong("deleted"),o.getString("pressure"))}.reversed()
  }.getOrDefault(emptyList())
 }
 fun add(entry:HistoryEntry){
  val items=load().reversed().toMutableList();items.add(entry);val a=JSONArray()
  items.takeLast(50).forEach{a.put(JSONObject().put("time",it.time).put("before",it.availableBefore).put("after",it.availableAfter).put("deleted",it.cacheDeleted).put("pressure",it.pressure))}
  prefs.edit().putString("items",a.toString()).apply()
 }
 fun clear(){prefs.edit().remove("items").apply()}
}
