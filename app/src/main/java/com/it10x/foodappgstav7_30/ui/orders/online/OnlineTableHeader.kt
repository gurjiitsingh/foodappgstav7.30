package com.it10x.foodappgstav7_30.ui.orders.online

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight

@Composable
fun OnlineOrderTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF64748B))
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        HeaderCell("Order#", 0.10f)
        HeaderCell("Source", 0.18f)
        HeaderCell("Amount", 0.13f)
        HeaderCell("Payment", 0.13f)
        HeaderCell("Status", 0.10f)
        HeaderCell("Method", 0.14f)
        HeaderCell("Time", 0.18f)

    }
}




@Composable
private fun RowScope.HeaderCell(text: String, weight: Float) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelSmall
    )
}