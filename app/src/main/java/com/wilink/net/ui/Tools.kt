package com.wilink.net.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wilink.net.NetAttacks
import com.wilink.net.RootShell
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun Tools(attacks: NetAttacks, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val root = remember { RootShell() }
    var log by remember { mutableStateOf(listOf("> ready")) }
    var job by remember { mutableStateOf<Job?>(null) }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("< BACK", style = TermStyle.copy(color = GreenDim), modifier = Modifier.clickable { onBack() })
        Header("NET_TOOLS")
        Text("ssid: ${attacks.currentSsid()}", style = TermStyle)
        Text("ip: ${attacks.currentIp()}", style = TermStyle.copy(color = GreenDim))
        Spacer(Modifier.height(10.dp))

        TButton("DISCOVER_DEVICES") {
            job?.cancel(); log = listOf("> arp")
            job = scope.launch { attacks.devices(root).forEach { log = log + "${it.first} ${it.second}" } }
        }
        Spacer(Modifier.height(6.dp))
        TButton("PING_GATEWAY_FLOOD") {
            job?.cancel(); log = listOf("> ping flood")
            val gw = attacks.currentIp().substringBeforeLast(".") + ".1"
            job = scope.launch { attacks.pingFlood(gw) { log = log + it } }
        }
        Spacer(Modifier.height(6.dp))
        TButton("STOP") { job?.cancel(); log = log + "> stopped" }
        Spacer(Modifier.height(10.dp))
        LogPane(log)
    }
}