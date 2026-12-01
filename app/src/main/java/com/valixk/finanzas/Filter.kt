package com.valixk.finanzas

data class Hit(val key: String, val text: String, val amount: Double, val income: Boolean, val usd: Boolean, val date: Long)

/** Misma regla que la app web: solo pasan mensajes con dinero (Q o $) que sean ingreso o gasto. */
object Filter {
    private val AMT = Regex("""(?:\bQ\.?|\bGTQ|\bUS\$|\bUSD|\$)\s*(\d{1,3}(?:,\d{3})*(?:\.\d{1,2})?|\d+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)
    private val OTP = Regex("""c[oó]digo|clave|\bPIN\b|token|\bOTP\b|verificaci[oó]n|contrase[nñ]a""", RegexOption.IGNORE_CASE)
    private val PROMO = Regex("""promoci[oó]n|\boferta|descuento|gana\s|cuotas sin|pre-?aprobad|tasa\s|cup[oó]n|participa""", RegexOption.IGNORE_CASE)
    private val REAL = Regex("""se acredit|dep[oó]sito de|retiro en|abono a|consumo tarjeta|compra aprobada""", RegexOption.IGNORE_CASE)
    private val INC = Regex("""dep[oó]sito|acreditad|acreditaci[oó]n|abono|recibi[oó]|recibiste|transferencia recibida|n[oó]mina|sueldo|pago recibido|te (?:enviaron|transfirieron|depositaron)|cr[eé]dito a (?:tu )?cuenta""", RegexOption.IGNORE_CASE)
    private val EXP = Regex("""compra|consumo|pago|retiro|d[eé]bito|cargo|transferencia|envi[oó]|retiraste|pagaste|debitad|transacci[oó]n""", RegexOption.IGNORE_CASE)
    private val OUT = Regex("""envi[oó]|retiro|compra|consumo|pagaste|debitad""", RegexOption.IGNORE_CASE)

    /** Solo bancos de la familia: G&T Continental (GTC / GYT) y BAC. Se mira el remitente y el texto. */
    private val BANK = Regex("""\bBAC\b|\bGTC\b|\bGYT\b|G\s*&\s*T|BIMOVIL|CREDOMATIC""", RegexOption.IGNORE_CASE)

    /** Solo movimientos reales; fuera promociones, ofertas de cuotas y traslados entre cuentas propias. */
    private val REALTX = Regex("""consumo tarjeta|compra\s+(?:aprobada\s+)?por|tu pago de\s.+se realiz|dep[oó]sito de|se acredit|retiro en|abono a""", RegexOption.IGNORE_CASE)
    private val NOISE = Regex("""compra hoy|paga hasta|paga menos|\bcuotas\b|\bMSI\b|disponible|pre-?aprobad|d[eé]bito por cuenta|transferencia entre|promoci|\boferta|PRF protege|Estrena""", RegexOption.IGNORE_CASE)

    fun isBank(sender: String?, body: String): Boolean =
        BANK.containsMatchIn(sender ?: "") || BANK.containsMatchIn(body)

    fun check(raw: String, date: Long, sender: String? = null): Hit? {
        if (!isBank(sender, raw)) return null
        val body = raw.replace(Regex("""\s+"""), " ").trim()
        if (NOISE.containsMatchIn(body)) return null
        if (body.length < 12) return null
        val m = AMT.find(body) ?: return null
        val inc = INC.containsMatchIn(body)
        val exp = EXP.containsMatchIn(body)
        if (!inc && !exp) return null
        if (PROMO.containsMatchIn(body) && !REAL.containsMatchIn(body)) return null
        if (OTP.containsMatchIn(body) && !REAL.containsMatchIn(body)) return null
        val amount = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
        if (amount <= 0) return null
        val usd = (m.value.contains("$") || m.value.contains("USD", true)) && !m.value.startsWith("Q", true)
        val income = inc && !OUT.containsMatchIn(body)
        return Hit(body.hashCode().toString() + "_" + date / 60000, body, amount, income, usd, date)
    }
}
