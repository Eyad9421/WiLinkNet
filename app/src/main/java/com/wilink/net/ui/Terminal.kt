package com.wilink.net.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Banner() {
    Text(
        "______  _____ __    __ __ _  __\n" +
        "/ /_(_) / (_) /___/ //_/ _ |/ /\n" +
        "/ __/ / / / /___/ ,< / __ /    \n" +
        "\\__/_/_/_/_/_/   /_/|_/_/ |_/  ",
        style = TermStyle.copy(fontSize = 9.sp, lineHeight = 10.sp)
    )
}

@Composable
fun Header(t: String) {
    Text("-------------------------------", style = TermStyle.copy(color = GreenDim))
    Text("> $t", style = TermStyle)
}

@Composable
fun TButton(label: String, accent: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .border(1.dp, if (accent) Green else GreenDim)
            .background(if (accent) Green.copy(alpha = 0.08f) else Bg)
            .clickable { onClick() }
            .padding(vertical = 11.dp, horizontal = 12.dp)
    ) { Text("$ $label", style = TermStyle) }
}

@Composable
fun LogPane(lines: List<String>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        lines.takeLast(400).forEach { Text(it, style = TermStyle.copy(color = GreenDim, fontSize = 11.sp)) }
    }
}