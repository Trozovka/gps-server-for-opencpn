package com.trozovka.gpsserver.play

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.android.billingclient.api.ProductDetails
import kotlinx.coroutines.launch

@Composable
fun ProSection(manager: PlayEntitlementManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pro by manager.pro.collectAsState()
    var asked by remember { mutableStateOf(false) }
    var product by remember { mutableStateOf<ProductDetails?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pro) {
        manager.refresh()
        product = if (manager.pro.value) null else manager.product()
        asked = true
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Pro", style = MaterialTheme.typography.titleMedium)
        Text(
            if (pro) "Pro is active: no session time limit. Works offline."
            else "Free: 2 hours per session. Pro: no time limit.",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (!pro) {
            val offer = product
            val price = offer?.oneTimePurchaseOfferDetails?.formattedPrice
            when {
                !asked -> Text("Asking Google Play...", style = MaterialTheme.typography.bodySmall)
                offer == null || price == null -> Text(
                    "The price is not available. Check the internet connection and open Settings again.",
                    style = MaterialTheme.typography.bodySmall,
                )
                else -> {
                    Button(
                        onClick = {
                            val activity = context as? Activity
                            if (activity == null || !manager.buy(activity, offer)) {
                                message = "Google Play could not open the purchase. Please try again."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) { Text("Get Pro: $price, one payment") }
                }
            }
        }
        TextButton(onClick = {
            scope.launch {
                manager.refresh()
                message = if (manager.pro.value) "Purchase found. Pro is active." else "No purchase found for this Google account."
            }
        }) { Text("Restore purchase") }
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
