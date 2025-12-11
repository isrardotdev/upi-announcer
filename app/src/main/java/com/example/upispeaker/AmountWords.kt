package com.example.upispeaker

import kotlin.math.floor

object AmountWords {

    fun amountToWords(amount: Double): String {
        val rupees = floor(amount).toLong()
        val paise = ((amount - rupees) * 100).toLong()

        val rupeesWords = numberToWordsIndian(rupees)
        val paiseWords =
            if (paise > 0) " and ${numberToWordsIndian(paise)} paise"
            else ""

        return "$rupeesWords rupees$paiseWords"
    }

    private fun numberToWordsIndian(n: Long): String {
        if (n == 0L) return "zero"

        val units = arrayOf(
            "", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
            "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"
        )
        val tens = arrayOf(
            "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
        )

        fun twoDigits(num: Int): String {
            return if (num < 20) {
                units[num]
            } else {
                val t = num / 10
                val u = num % 10
                tens[t] + (if (u != 0) " ${units[u]}" else "")
            }
        }

        val parts = mutableListOf<String>()
        var x = n

        if (x >= 10000000) {
            val crores = (x / 10000000).toInt()
            parts.add("${twoDigits(crores)} crore")
            x %= 10000000
        }
        if (x >= 100000) {
            val lakhs = (x / 100000).toInt()
            parts.add("${twoDigits(lakhs)} lakh")
            x %= 100000
        }
        if (x >= 1000) {
            val thousands = (x / 1000).toInt()
            parts.add("${twoDigits(thousands)} thousand")
            x %= 1000
        }
        if (x >= 100) {
            val hundreds = (x / 100).toInt()
            parts.add("${units[hundreds]} hundred")
            x %= 100
        }
        if (x > 0) {
            if (parts.isNotEmpty()) parts.add("and")
            parts.add(twoDigits(x.toInt()))
        }

        return parts.joinToString(" ")
    }
}
