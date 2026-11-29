package com.wilink.net

import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager

data class Net(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val freq: Int,
    val caps: String,
    val vendor: String,
    val wps: Boolean,
    val score: Int,
    val notes: List<String>
) {
    fun channel(): Int = if (freq < 3000) (freq - 2407) / 5 else (freq - 5000) / 5
}

class ScanEngine(private val ctx: Context) {

    private val wm = ctx.applicationContext
        .getSystemService(Context.WIFI_SERVICE) as WifiManager

    private val oui: Map<String, String> = runCatching {
        ctx.assets.open("oui.db").bufferedReader().readLines()
            .mapNotNull { l -> l.split("|").takeIf { it.size == 2 }?.let { it[0] to it[1] } }
            .toMap()
    }.getOrDefault(emptyMap())

    @Suppress("DEPRECATION")
    fun scan(): List<Net> {
        runCatching { wm.startScan() }
        return wm.scanResults
            .filter { it.SSID.isNotBlank() }
            .distinctBy { it.BSSID }
            .sortedByDescending { it.level }
            .map { toNet(it) }
    }

    private fun toNet(r: ScanResult): Net {
        val vendor = oui[r.BSSID.uppercase().replace(":", "").take(6)] ?: "unknown"
        val wps = r.capabilities.contains("WPS", true) ||
                vendor in setOf("TP-LINK", "D-Link", "NETGEAR", "ASUS", "Cisco-Linksys")
        val notes = buildList {
            if (r.capabilities.contains("WEP", true)) add("WEP")
            if (r.capabilities.contains("WPA") && !r.capabilities.contains("RSN")) add("WPA1")
            if (r.capabilities.contains("RSN")) add("WPA2")
            if (r.capabilities.contains("SAE")) add("WPA3")
            if (wps) add("WPS")
        }
        return Net(r.SSID, r.BSSID, r.level, r.frequency, r.capabilities, vendor, wps, score(r, wps), notes)
    }

    private fun score(r: ScanResult, wps: Boolean): Int {
        var s = 0
        if (r.capabilities.contains("WEP", true)) s += 70
        if (wps) s += 45
        if (r.capabilities.contains("WPA") && !r.capabilities.contains("RSN")) s += 20
        if (r.capabilities.contains("RSN") && !r.capabilities.contains("SAE")) s += 8
        if (r.capabilities.contains("SAE")) s -= 12
        if (r.level > -55) s += 10
        return s.coerceIn(0, 100)
    }
}