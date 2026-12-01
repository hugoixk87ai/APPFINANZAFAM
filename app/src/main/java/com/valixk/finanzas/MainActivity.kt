package com.valixk.finanzas

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** El presupuesto (claude.ai) dentro de la app. Los SMS con dinero se le entregan por FFNative. */
class MainActivity : Activity() {
    private val url = "https://claude.ai/artifact/4r1YpTmFMt9taPUGTTq6k9"
    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.cacheMode = WebSettings.LOAD_DEFAULT
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
        web.addJavascriptInterface(Bridge(), "FFNative")
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
                val h = r.url.host ?: return true
                val ok = h == "claude.ai" || h.endsWith(".claude.ai") || h.endsWith(".anthropic.com") || h == "anthropic.com" || h.endsWith(".claudeusercontent.com")
                if (ok) return false
                try { startActivity(Intent(Intent.ACTION_VIEW, r.url)) } catch (e: Exception) { }
                return true
            }
        }
        pedirPermisos()
        web.loadUrl(url)
    }

    private fun pedirPermisos() {
        val p = mutableListOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
        if (Build.VERSION.SDK_INT >= 33) p.add(Manifest.permission.POST_NOTIFICATIONS)
        val falta = p.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (falta.isNotEmpty()) requestPermissions(falta.toTypedArray(), 1)
    }

    override fun onKeyDown(k: Int, e: KeyEvent): Boolean {
        if (k == KeyEvent.KEYCODE_BACK && web.canGoBack()) { web.goBack(); return true }
        return super.onKeyDown(k, e)
    }

    inner class Bridge {
        @JavascriptInterface fun has(): Boolean = Store.all(this@MainActivity).isNotEmpty()

        /** Entrega los mensajes pendientes (uno por línea, con fecha dd/MM/yyyy) y vacía la lista. */
        @JavascriptInterface fun take(): String {
            val l = Store.all(this@MainActivity)
            if (l.isEmpty()) return ""
            val f = SimpleDateFormat("dd/MM/yyyy", Locale.US)
            val t = l.sortedBy { it.date }.joinToString("\n") { it.text.replace("\n", " ") + " " + f.format(Date(it.date)) }
            Store.clear(this@MainActivity)
            return t
        }

        /** Lee el buzón de los últimos 60 días y guarda lo que traiga dinero. Devuelve cuántos nuevos. */
        @JavascriptInterface fun scan(): Int {
            if (checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return 0
            val desde = System.currentTimeMillis() - 60L * 24 * 3600 * 1000
            var n = 0
            try {
                contentResolver.query(Uri.parse("content://sms/inbox"), arrayOf("body", "date", "address"), "date>?", arrayOf(desde.toString()), "date DESC")?.use { c ->
                    while (c.moveToNext()) {
                        val h = Filter.check(c.getString(0) ?: "", c.getLong(1), c.getString(2)) ?: continue
                        if (Store.add(this@MainActivity, h)) n++
                    }
                }
            } catch (e: Exception) { }
            return n
        }

        /** Lee el buzón entre dos fechas (yyyy-MM-dd; vacío = sin límite) y guarda lo que traiga dinero. */
        @JavascriptInterface fun scanRange(from: String, to: String): Int {
            if (checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return 0
            val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val ini = try { if (from.isBlank()) 0L else f.parse(from)!!.time } catch (e: Exception) { 0L }
            val fin = try { if (to.isBlank()) Long.MAX_VALUE else f.parse(to)!!.time + 24L * 3600 * 1000 } catch (e: Exception) { Long.MAX_VALUE }
            var n = 0
            try {
                contentResolver.query(Uri.parse("content://sms/inbox"), arrayOf("body", "date", "address"), "date>=? AND date<?", arrayOf(ini.toString(), fin.toString()), "date DESC")?.use { c ->
                    while (c.moveToNext()) {
                        val h = Filter.check(c.getString(0) ?: "", c.getLong(1), c.getString(2)) ?: continue
                        if (Store.add(this@MainActivity, h)) n++
                    }
                }
            } catch (e: Exception) { }
            return n
        }
    }
}
