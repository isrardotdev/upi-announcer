package com.example.upispeaker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    // Keywords that suggest money IN (incoming payment)
    private val creditHints = listOf(
        "credited",
        "received",
        "payment received",
        "has been received",
        "has been credited",
        "upi credit",
        "inward"
    )

    // Keywords that suggest money OUT (ignore these)
    private val debitHints = listOf(
        "debited",
        "sent",
        "paid",
        "you have paid",
        "transfer to",
        "outgoing",
        "reversed",
        "reversal"
    )

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") return

        val bundle: Bundle? = intent.extras
        if (bundle == null) return

        val pdus = bundle["pdus"] as? Array<*>
        val format = bundle.getString("format")
        if (pdus == null) return

        val watchedSender = Prefs.getSenderId(context).uppercase().trim()

        for (pdu in pdus) {
            val sms = SmsMessage.createFromPdu(pdu as ByteArray, format)
            val sender = (sms.originatingAddress ?: "").uppercase().trim()
            val body = sms.messageBody ?: ""

            Log.d("SmsReceiver", "SMS from $sender : $body")

            // Only continue if sender matches what user saved
            if (watchedSender.isNotEmpty() && sender.contains(watchedSender).not()) {
                continue
            }

            val lowerBody = body.lowercase()

            // Ignore if it sounds like debit/outgoing
            if (debitHints.any { lowerBody.contains(it) }) {
                Log.d("SmsReceiver", "Message looks like DEBIT, ignoring.")
                continue
            }

            // Only continue if it looks like credit/incoming
            val looksCredit = creditHints.any { lowerBody.contains(it) }
            if (!looksCredit) {
                Log.d("SmsReceiver", "Doesn't look like incoming credit, ignoring.")
                continue
            }

            // Extract amount (₹1234.50, Rs. 1,234.00, INR 200 etc.)
            val amount = extractAmount(body)
            if (amount == null) {
                Log.d("SmsReceiver", "Couldn't parse amount.")
                continue
            }

            val spoken = buildSpokenLine(amount)
            Log.d("SmsReceiver", "SPEAK: $spoken")

            TtsSingleton.speak(context.applicationContext, spoken)
        }
    }

    private fun extractAmount(source: String): Double? {
        val regex = Regex(
            pattern = """(?:₹|INR|Rs\.?)\s*([0-9,]+(?:\.[0-9]{1,2})?)""",
            option = RegexOption.IGNORE_CASE
        )
        val match = regex.find(source)
        val raw = match?.groups?.get(1)?.value ?: return null
        val clean = raw.replace(",", "")
        return clean.toDoubleOrNull()
    }

    private fun buildSpokenLine(amount: Double): String {
        val words = AmountWords.amountToWords(amount)
        return "Payment received. $words."
    }
}
