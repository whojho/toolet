package com.example.todolist

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Context.todoDataStore by preferencesDataStore(name = "todo_lists")

class TodoStorage(private val context: Context) {
    private val key = stringPreferencesKey("lists_json")

    val listsFlow: Flow<List<TodoListSheet>> = context.todoDataStore.data.map { prefs ->
        val raw = prefs[key] ?: return@map defaultLists()
        runCatching { decodeLists(raw) }.getOrElse { defaultLists() }
    }

    suspend fun saveLists(lists: List<TodoListSheet>) {
        val snapshot = lists.map { sheet -> sheet.copy(items = sheet.items.toList()) }
        val payload = withContext(Dispatchers.Default) { encodeLists(snapshot) }
        context.todoDataStore.edit { prefs ->
            prefs[key] = payload
        }
    }
}

fun defaultLists(): List<TodoListSheet> = listOf(
    TodoListSheet(title = "My list", items = listOf(TodoItem()))
)

private fun encodeLists(lists: List<TodoListSheet>): String {
    val arr = JSONArray()
    lists.forEach { sheet ->
        val obj = JSONObject()
        obj.put("id", sheet.id)
        obj.put("title", sheet.title)
        val items = JSONArray()
        sheet.items.forEach { item ->
            val io = JSONObject()
            io.put("id", item.id)
            io.put("text", item.text)
            items.put(io)
        }
        obj.put("items", items)
        arr.put(obj)
    }
    return arr.toString()
}

private fun decodeLists(raw: String): List<TodoListSheet> {
    val arr = JSONArray(raw)
    if (arr.length() == 0) return defaultLists()
    val result = mutableListOf<TodoListSheet>()
    for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }
        val title = obj.optString("title", "List")
        val itemsArr = obj.optJSONArray("items") ?: JSONArray()
        val items = mutableListOf<TodoItem>()
        for (j in 0 until itemsArr.length()) {
            val io = itemsArr.getJSONObject(j)
            items.add(
                TodoItem(
                    id = io.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    text = io.optString("text", "")
                )
            )
        }
        result.add(
            TodoListSheet(
                id = id,
                title = title,
                items = normalizeItems(items.ifEmpty { listOf(TodoItem()) })
            )
        )
    }
    return result.ifEmpty { defaultLists() }
}
