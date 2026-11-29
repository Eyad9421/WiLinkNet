package com.wilink.net.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun MainMenu(onInterfere: () -> Unit, onTools: () -> Unit) {
    var booted by remember { mutableStateOf(false) }
    val lines = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        for (l in listOf(
            "[ ok ] mount /dev/wilink",
            "[ ok ] wlan0 up",
            "[ ok ] supplicant bridge",
            "[ ok ] oui database",
            "[ ok ] attack engines",
            "[ !! ] root: see scan screen"
        )) { lines.add(l); delay(180) }
        booted = true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Banner()
        Spacer(Modifier.height(12.dp))
        Text("WiLink Net v1.2.0", style = TermStyle.copy(color = GreenDim))
        Spacer(Modifier.height(10.dp))
        lines.forEach { Text(it, style = TermStyle.copy(color = GreenDim)) }
        Spacer(Modifier.height(16.dp))

        if (booted) {
            Header("SELECT_MODULE")
            TButton("NETWORK_INTERFERE", accent = true, onClick = onInterfere)
            Spacer(Modifier.height(8.dp))
            TButton("NET_TOOLS", onClick = onTools)
            Spacer(Modifier.height(8.dp))
            TButton("ABOUT") { lines.add("[ * ] scan > tap net > action") }
            Spacer(Modifier.height(20.dp))
            Text("_", style = TermStyle)
        }
    }
}