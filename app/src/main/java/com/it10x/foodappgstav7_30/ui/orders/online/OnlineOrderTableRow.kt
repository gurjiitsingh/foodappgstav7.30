package com.it10x.foodappgstav7_30.ui.orders.online

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.it10x.foodappgstav7_30.data.online.models.OrderMasterData
import com.it10x.foodappgstav7_30.utils.formatter.MoneyFormatter
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
@Composable
fun OnlineOrderTableRow(
    order: OrderMasterData,
    currencyCode: String,
    localeTag: String,
    onOrderClick: () -> Unit,
    onPrintClick: () -> Unit,
    orderStatus: String,
    onStatusChange: (String) -> Unit
) {

    var showRejectDialog by remember(order.id) {
        mutableStateOf(false)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOrderClick() }
            .padding(
                vertical = 8.dp,
                horizontal = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Order #
        Text(
            text = "#${order.srno}",
            modifier = Modifier.weight(0.12f),
            style = MaterialTheme.typography.bodySmall
        )

        // Order Type
        Text(
            text = order.source ?: "POS",
            modifier = Modifier.weight(0.22f),
            style = MaterialTheme.typography.bodySmall
        )

        // Amount
        Text(
            text = MoneyFormatter.format(
                amount = anyToDouble(order.grandTotal),
                currencyCode = currencyCode,
                localeTag = localeTag
            ),
            modifier = Modifier.weight(0.15f),
            fontWeight = FontWeight.Medium
        )


        // Payment
        Column(
            modifier = Modifier.weight(0.20f)
        ) {
            Text(
                text = "${order.paymentMode ?: "-"} / ${order.paymentMethod ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 5.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${order.paymentProvider ?: "-"} • ${order.paymentStatus ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Status
        Text(
            text = order.orderStatus ?: "NEW",
            modifier = Modifier.weight(0.16f),
            color = when (order.orderStatus) {
                "RECEIVED" -> Color(0xFF1976D2)
                "NEW" -> Color(0xFF1976D2)
                "CONFIRMED" -> Color(0xFF388E3C)
                "PROCESSING" -> Color(0xFFEF6C00)
                "READY" -> Color(0xFF2E7D32)
                "REJECTED", "CANCELLED" -> Color(0xFFD32F2F)
                else -> Color.DarkGray
            },
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = "${order.paymentProvider}",
            modifier = Modifier.weight(0.15f),
            style = MaterialTheme.typography.bodySmall
        )

        // Time
        Text(
            text = formatPosTime(order.createdAtMillis),
            modifier = Modifier.weight(0.20f),
            style = MaterialTheme.typography.bodySmall
        )

        // Print
        IconButton(
            onClick = { onPrintClick() },
            modifier = Modifier.weight(0.08f)
        ) {
            Icon(
                imageVector = Icons.Filled.Print,
                contentDescription = "Print Order",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }



// Order Actions
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // LEFT SIDE - REJECT
        // LEFT SIDE - REJECT + DELAY
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    showRejectDialog = true
                },
                enabled = orderStatus in listOf(
                    "RECEIVED",
                    "NEW",
                    "CONFIRMED"
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F),
                    contentColor = Color.White
                )
            ) {
                Text("REJECT")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    onStatusChange("DELAYED")
                },
                enabled = orderStatus in listOf(
                    "RECEIVED",
                    "CONFIRMED",
                    "PROCESSING",
                    "DELAYED"
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFA000),
                    contentColor = Color.Black
                )
            ) {
                Text("DELAY")
            }
        }

        // RIGHT SIDE - ORDER PROGRESSION
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Button(
                onClick = {
                    onStatusChange("CONFIRMED")
                },
                enabled = orderStatus == "RECEIVED" ||
                        orderStatus == "NEW"
            ) {
                Text("Confirm Order")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    onStatusChange("PROCESSING")
                },
                enabled = orderStatus == "CONFIRMED" ||
                        orderStatus == "PROCESSING"
            ) {
                Text("PROCESSING")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    onStatusChange("READY")
                },
                enabled = orderStatus == "PROCESSING" ||
                        orderStatus == "READY"
            ) {
                Text("Order Ready")
            }
        }
    }

// Reject confirmation
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = {
                showRejectDialog = false
            },
            title = {
                Text("Reject Order?")
            },
            text = {
                Text("Are you sure you want to reject order #${order.srno}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRejectDialog = false
                        onStatusChange("REJECTED")
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFD32F2F)
                    )
                ) {
                    Text("Reject Order")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRejectDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    Divider()
}

//private fun anyToDouble(value: Any?): Double {
//    return when (value) {
//        is Number -> value.toDouble()
//        is String -> value.toDoubleOrNull() ?: 0.0
//        else -> 0.0
//    }
//}

private fun formatPosTime(timestamp: Long): String {
    if (timestamp == 0L) return "-"

    val sdf = SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    )

    return sdf.format(Date(timestamp))
}