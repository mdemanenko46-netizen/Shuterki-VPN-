package com.shuterki.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream

private val Background = Color(0xFF090D18)
private val Panel = Color(0xFF151C2B)
private val Accent = Color(0xFF63E6BE)
private val Muted = Color(0xFF9AA7BA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ShuterkiVpnApp() } }
    }
}

private class ShuterkiTunnel : Tunnel {
    override fun getName() = "shuterki"
    override fun onStateChange(newState: Tunnel.State) = Unit
}

@Composable
private fun ShuterkiVpnApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as ComponentActivity
    val backend = remember { GoBackend(context) }
    val tunnel = remember { ShuterkiTunnel() }
    val scope = rememberCoroutineScope()

    var configText by remember { mutableStateOf("") }
    var connected by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("NOT CONNECTED") }
    var message by remember { mutableStateOf("Import your WireGuard configuration to begin.") }
    var pendingConfig by remember { mutableStateOf<Config?>(null) }

    fun connectWith(config: Config) {
        scope.launch {
            busy = true
            message = "Connecting…"
            try {
                withContext(Dispatchers.IO) {
                    backend.setState(tunnel, Tunnel.State.UP, config)
                }
                connected = true
                status = "CONNECTED"
                message = "WireGuard tunnel is active."
            } catch (e: Exception) {
                connected = false
                status = "NOT CONNECTED"
                message = e.localizedMessage ?: "Could not start the VPN tunnel."
            } finally {
                busy = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val config = pendingConfig
        pendingConfig = null
        if (result.resultCode == Activity.RESULT_OK && config != null) {
            connectWith(config)
        } else {
            message = "VPN permission was not granted."
        }
    }

    fun requestConnect() {
        try {
            val parsed = Config.parse(ByteArrayInputStream(configText.toByteArray(Charsets.UTF_8)))
            val intent: Intent? = VpnService.prepare(context)
            if (intent != null) {
                pendingConfig = parsed
                permissionLauncher.launch(intent)
            } else {
                connectWith(parsed)
            }
        } catch (e: Exception) {
            message = "Invalid WireGuard configuration: ${e.localizedMessage ?: "check the text"}"
        }
    }

    fun disconnect() {
        scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    backend.setState(tunnel, Tunnel.State.DOWN, null)
                }
                connected = false
                status = "NOT CONNECTED"
                message = "VPN disconnected."
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Could not disconnect."
            } finally {
                busy = false
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = Background) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(Accent.copy(alpha = .14f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Accent)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("SHUTERKI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("VPN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 3.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("0.2.0", color = Muted, fontSize = 11.sp)
            }

            Spacer(Modifier.height(34.dp))
            Text("YOUR CONNECTION", color = Muted, fontSize = 12.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text(status, color = if (connected) Accent else Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(message, color = Muted, fontSize = 13.sp)

            Spacer(Modifier.height(24.dp))
            Box(Modifier.size(112.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "VPN status",
                    tint = if (connected) Accent else Muted,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Public, contentDescription = null, tint = Accent)
                Text("  WIREGUARD CONFIGURATION", color = Muted, fontSize = 12.sp, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = configText,
                onValueChange = { configText = it },
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(min = 150.dp, max = 270.dp),
                placeholder = { Text("[Interface]  and  [Peer]…", color = Muted) },
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Panel,
                    cursorColor = Accent
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Paste your private WireGuard config here. It stays in app memory and is not uploaded.",
                color = Muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { if (connected) disconnect() else requestConnect() },
                enabled = !busy && (connected || configText.isNotBlank()),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (connected) Color(0xFF8B3540) else Accent,
                    contentColor = if (connected) Color.White else Background,
                    disabledContainerColor = Panel,
                    disabledContentColor = Muted
                )
            ) {
                Text(
                    if (busy) "PLEASE WAIT…" else if (connected) "DISCONNECT" else "CONNECT",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("SHUTERKI VPN • WIREGUARD", color = Muted, fontSize = 10.sp)
        }
    }
}