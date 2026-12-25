package com.shuterki.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090D18)
private val Panel = Color(0xFF151C2B)
private val Accent = Color(0xFF63E6BE)
private val Muted = Color(0xFF9AA7BA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ShuterkiVpnApp()
            }
        }
    }
}

@Composable
private fun ShuterkiVpnApp() {
    var selectedCountry by remember { mutableStateOf("Germany") }
    val countries = listOf(
        "Germany" to "🇩🇪",
        "Netherlands" to "🇳🇱",
        "United States" to "🇺🇸"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Accent.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Accent
                    )
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("SHUTERKI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("VPN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 3.sp)
                }
            }

            Spacer(modifier = Modifier.height(62.dp))

            Text("YOUR CONNECTION", color = Muted, fontSize = 12.sp, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("NOT CONNECTED", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "A VPN server has not been configured yet.",
                color = Muted,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Panel, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .background(Accent.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "VPN locked",
                        tint = Accent,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(42.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    tint = Accent
                )
                Text(
                    "  SERVER LOCATION",
                    color = Muted,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            countries.forEach { (country, flag) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (selectedCountry == country) Accent.copy(alpha = 0.12f) else Panel,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedCountry = country }
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(flag, fontSize = 20.sp)
                    Text(
                        country,
                        color = Color.White,
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        fontSize = 14.sp
                    )
                    Text(
                        if (selectedCountry == country) "SELECTED" else "SELECT",
                        color = if (selectedCountry == country) Accent else Muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Panel,
                    disabledContentColor = Muted
                )
            ) {
                Text("SERVER NOT CONFIGURED", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("SHUTERKI VPN  •  VERSION 0.1.0", color = Muted, fontSize = 10.sp)
        }
    }
}
