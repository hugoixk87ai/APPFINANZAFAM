package com.valixk.finanzas

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (i.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(i)
        if (msgs.isNullOrEmpty()) return
        val body = msgs.joinToString("") { it.messageBody ?: "" }
        val hit = Filter.check(body, System.currentTimeMillis(), msgs[0].originatingAddress) ?: return
        if (!Store.add(c, hit)) return
        notify(c, hit)
    }

    private fun notify(c: Context, h: Hit) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("din", "Movimientos de dinero", NotificationManager.IMPORTANCE_HIGH))
        val pi = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val cur = if (h.usd) "US$" else "Q"
        val title = (if (h.income) "Ingreso " else "Gasto ") + cur + String.format("%,.2f", h.amount)
        val n = android.app.Notification.Builder(c, "din")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(h.text.take(80))
            .setStyle(android.app.Notification.BigTextStyle().bigText(h.text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        nm.notify((h.key.hashCode() and 0x7fffffff), n)
    }
}
