package com.wilink.net

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.wilink.net.ui.*

class MainActivity : ComponentActivity() {

    private val perms = if (Build.VERSION.SDK_INT >= 33)
        arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES, Manifest.permission.ACCESS_FINE_LOCATION)
    else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

    private val req = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        req.launch(perms)

        val engine = ScanEngine(this)
        val attacks = NetAttacks(this)
        val root = RootShell()

        setContent {
            WiLinkTheme {
                var screen by remember { mutableStateOf("main") }
                when (screen) {
                    "main" -> MainMenu(
                        onInterfere = { screen = "scan" },
                        onTools = { screen = "tools" }
                    )
                    "scan" -> NetList(engine, attacks, root) { screen = "main" }
                    else -> Tools(attacks) { screen = "main" }
                }
            }
        }
    }
}