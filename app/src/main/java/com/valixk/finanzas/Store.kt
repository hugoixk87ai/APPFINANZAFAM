package com.valixk.finanzas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Lista local de mensajes con dinero pendientes de pasar al presupuesto. */
object Store {
    private fun sp(c: Context) = c.getSharedPreferences("pend", Context.MODE_PRIVATE)

    fun all(c: Context): List<Hit> {
        val a = JSONArray(sp(c).getString("list", "[]"))
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Hit(o.getString("k"), o.getString("t"), o.getDouble("a"), o.getBoolean("i"), o.getBoolean("u"), o.getLong("d"))
        }
    }

    @Synchronized
    fun add(c: Context, h: Hit): Boolean {
        val cur = all(c)
        if (cur.any { it.key == h.key }) return false
        save(c, cur + h)
        return true
    }

    fun clear(c: Context) = save(c, emptyList())

    private fun save(c: Context, l: List<Hit>) {
        val a = JSONArray()
        l.forEach { a.put(JSONObject().put("k", it.key).put("t", it.text).put("a", it.amount).put("i", it.income).put("u", it.usd).put("d", it.date)) }
        sp(c).edit().putString("list", a.toString()).apply()
    }
}
