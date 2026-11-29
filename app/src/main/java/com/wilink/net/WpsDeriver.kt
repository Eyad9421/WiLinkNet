package com.wilink.net

object WpsDeriver {

    /** Standard WPS PIN checksum digit for a 7-digit prefix. */
    fun checksum(pin7: String): String {
        var acc = 0
        for (i in 0..6) {
            val d = pin7[i] - '0'
            acc += if (i % 2 == 0) d * 3 else d
        }
        return ((10 - acc % 10) % 10).toString()
    }

    /** ComputePIN: Belkin / Netgear / Linksys / TP-Link style, all digits from BSSID. */
    fun computePin(bssid: String): String {
        val mac = bssid.uppercase().replace(":", "").replace("-", "")
        val n = mac.take(12).toLong(16)
        val h1 = n / 1_000_000_000L
        val h2 = n / 100_000_000L % 10
        val h3 = n / 1_000_000L % 10
        val s1 = (h2 + h3) % 10
        val s2 = (h1 + 9) % 10
        val pin = "$h1$h2$s1$h3$s2"
        return pin + checksum(pin)
    }

    /** D-Link style: last 4 BSSID bytes, decimal. */
    fun dlinkPin(bssid: String): String {
        val last = bssid.uppercase().replace(":", "").takeLast(4)
        val dec = last.toLong(16).toString().padStart(8, '0').take(7)
        return dec + checksum(dec)
    }

    /** Attempt order: known defaults, then sequential from [start]. */
    fun sequence(start: Int = 0): Sequence<String> = sequence {
        for (d in listOf("12345670", "00000000", "11111111", "88888888", "12345678"))
            if (d.toInt() >= start) yield(d)
        var i = maxOf(start, 1_000_000)
        while (i <= 99_999_999) {
            val p = i.toString().padStart(7, '0')
            yield(p + checksum(p))
            i++
        }
    }
}