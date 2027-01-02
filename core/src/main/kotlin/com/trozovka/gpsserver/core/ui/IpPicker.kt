package com.trozovka.gpsserver.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * The small card with what the user types into OpenCPN: this phone's address and the port.
 * The server listens on every address of the phone (USB cable, Wi-Fi, hotspot). Each address says
 * which one it is. With more than one address, a tap marks the one in use, as a reminder only.
 */
@Composable
fun IpPicker(
    addresses: List<com.trozovka.gpsserver.core.network.PhoneAddress>,
    selected: String?,
    port: Int,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Type in OpenCPN", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (addresses.isEmpty()) {
                CardRow("Address") { Text("No network interface found", style = MaterialTheme.typography.bodyMedium) }
            }
            addresses.forEach { item ->
                CardRow("Address", if (addresses.size > 1) Modifier.clickable { onSelect(item.address) } else Modifier) {
                    Text(item.address, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(item.kind, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (addresses.size > 1 && item.address == selected) {
                        Icon(Icons.Filled.Check, contentDescription = "Selected", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            CardRow("Port") { Text("$port", fontWeight = FontWeight.Bold) }
            if (addresses.size > 1) {
                Text("Use the address of the network the laptop is on.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CardRow(label: String, modifier: Modifier = Modifier, value: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(88.dp))
        value()
    }
}
