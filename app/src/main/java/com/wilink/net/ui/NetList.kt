package com.wilink.net.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wilink.net.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun NetList(engine: ScanEngine, attacks: NetAttacks, root: RootShell, onBack: () -> Unit) {
    var nets by remember { mutableStateOf<List<Net>>(emptyList()) }
    var q by remember { mutableStateOf("") }
    var sel by remember { mutableStateOf<Net?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            nets = withContext(Dispatchers.IO) { runCatching { engine.scan() }.getOrDefault(emptyList()) }
            delay(5000)
        }
    }

    val shown = nets.filter { it.ssid.contains(q, true) || it.bssid.contains(q, true) }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("< BACK", style = TermStyle.copy(color = GreenDim), modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().border(1.dp, GreenDim).padding(10.dp)) {
            BasicTextField(
                value = q, onValueChange = { q = it },
                textStyle = TermStyle, cursorBrush = SolidColor(Green),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (q.isEmpty()) Text("search ssid...", style = TermStyle.copy(color = GreenDim))
                    inner()
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text("${shown.size} nets / ${nets.count { it.wps }} wps / ${nets.count { it.score > 60 }} easy",
            style = TermStyle.copy(color = GreenDim, fontSize = 11.sp))
        Spacer(Modifier.height(6.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(shown, key = { it.bssid }) { n -> NetRow(n) { sel = n } }
        }
    }

    sel?.let { n -> NetDialog(n, root, attacks) { sel = null } }
}

@Composable
private fun NetRow(n: Net, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .border(1.dp, GreenDim.copy(alpha = 0.4f))
            .clickable { onClick() }.padding(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(n.ssid.take(24), style = TermStyle)
            Text("${n.rssi}dBm", style = TermStyle.copy(color = if (n.rssi > -60) Green else GreenDim))
        }
        Text("${n.bssid} ch${n.channel()} ${n.vendor}",
            style = TermStyle.copy(color = GreenDim, fontSize = 11.sp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            n.notes.forEach { tag ->
                val c = when (tag) { "WEP" -> Red; "WPS" -> Amber; "WPA3" -> Cyan; else -> GreenDim }
                Text(tag, style = TermStyle.copy(color = c, fontSize = 11.sp))
            }
            Spacer(Modifier.weight(1f))
            Text("${n.score}%", style = TermStyle.copy(color = scoreColor(n.score)))
        }
    }
}

private fun scoreColor(s: Int) = when { s > 60 -> Red; s > 30 -> Amber; else -> Green }