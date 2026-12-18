package tw.expirybook

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal fun MainActivity.exportMcpData() {
    try {
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type="application/json"; putExtra(Intent.EXTRA_TITLE,"items.json")
        },2001)
    } catch(_: ActivityNotFoundException) { toast("找不到檔案儲存工具") }
}

internal fun MainActivity.exportMcpResult(requestCode: Int,resultCode: Int,data: Intent?) {
    if(requestCode!=2001 || resultCode!=Activity.RESULT_OK) return
    val uri=data?.data ?: return toast("未取得儲存位置，請重試")
    val context=applicationContext
    toast("正在匯出 MCP 資料…")
    Thread({
        val success=runCatching {
            val json=Store(context).use { source ->
                val db=source.readableDatabase
                db.beginTransaction()
                try { McpSnapshot.json(source.items(),source.tags()) } finally { db.endTransaction() }
            }
            val stream=context.contentResolver.openOutputStream(uri,"wt") ?: error("無法寫入檔案")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
        }.isSuccess
        runOnUiThread { if(!isDestroyed) toast(if(success) "MCP 資料已匯出" else "匯出失敗，請重試或選擇其他位置") }
    },"mcp-snapshot-export").start()
}

/** Versioned interchange format for the local, read-only MCP companion. */
object McpSnapshot {
    fun json(items: List<Stuff>,tags: List<Tag>,now: Date=Date(),zone: TimeZone=TimeZone.getDefault()): String {
        val timestamp=SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'",Locale.US).apply { timeZone=TimeZone.getTimeZone("UTC") }.format(now)
        return JSONObject().apply {
            put("schema_version",1)
            put("app","有效期限簿")
            put("exported_at",timestamp)
            put("timezone",zone.id)
            put("tags",JSONArray().apply { tags.forEachIndexed { index, tag -> put(JSONObject().apply {
                put("id",tag.id); put("name",tag.name); put("icon",tag.icon)
                put("color",String.format(Locale.US,"#%06X",tag.color and 0xFFFFFF)); put("sort_order",index)
            }) } })
            put("items",JSONArray().apply { items.sortedBy { it.id }.forEach { item -> put(JSONObject().apply {
                put("id",item.id); put("name",item.name); put("expiry_date",item.expiry); put("created_date",item.created)
                put("status",listOf("in_use","used_up","discarded")[item.status]); put("note",item.note)
                put("tag_ids",JSONArray(item.tags.sorted()))
                put("reminder",JSONObject().apply { put("enabled",item.reminder); put("days_before",item.days); put("minute_of_day",item.minute) })
            }) } })
        }.toString(2)
    }
}
