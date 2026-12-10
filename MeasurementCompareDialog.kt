package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BodyMeasurementEntity
import com.example.data.ClientEntity
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MeasurementCompareDialog(
    client: ClientEntity,
    measurements: List<BodyMeasurementEntity>,
    onDismiss: () -> Unit
) {
    if (measurements.isEmpty()) {
        onDismiss()
        return
    }

    // Default to oldest / previous (A) and newest / recent (B)
    val sorted = remember(measurements) { measurements.sortedBy { it.date } }
    var selectedA by remember { mutableStateOf(sorted.firstOrNull() ?: measurements.first()) }
    var selectedB by remember { mutableStateOf(sorted.lastOrNull() ?: measurements.first()) }

    var expandedDropdownA by remember { mutableStateOf(false) }
    var expandedDropdownB by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES"))

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(680.dp)
                .padding(vertical = 16.dp)
                .testTag("measurement_compare_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NovaElectricBlue.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CompareArrows,
                                    contentDescription = null,
                                    tint = NovaBrightBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "COMPARAR MEDICIONES",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = client.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaBrightBlue
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Selectors for Measurement A and B
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Measurement A Selector
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDropdownA = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, NovaBrightBlue.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "MEDICIÓN A (ANTERIOR)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NovaBrightBlue
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dateFormat.format(Date(selectedA.date)),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandedDropdownA,
                            onDismissRequest = { expandedDropdownA = false }
                        ) {
                            sorted.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = dateFormat.format(Date(item.date)) + (item.weight?.let { " ($it kg)" } ?: ""),
                                            fontWeight = if (item.id == selectedA.id) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedA = item
                                        expandedDropdownA = false
                                    }
                                )
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = NovaBrightBlue,
                        modifier = Modifier.size(20.dp)
                    )

                    // Measurement B Selector
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDropdownB = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, NovaBrightBlue)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "MEDICIÓN B (ACTUAL)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NovaBrightBlue
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dateFormat.format(Date(selectedB.date)),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandedDropdownB,
                            onDismissRequest = { expandedDropdownB = false }
                        ) {
                            sorted.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = dateFormat.format(Date(item.date)) + (item.weight?.let { " ($it kg)" } ?: ""),
                                            fontWeight = if (item.id == selectedB.id) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedB = item
                                        expandedDropdownB = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Comparison List
                val comparisonFields = listOf(
                    ComparisonItem("PESO", "kg", selectedA.weight, selectedB.weight),
                    ComparisonItem("PECHO", "cm", selectedA.chest, selectedB.chest),
                    ComparisonItem("BRAZO 1", "cm", selectedA.arm1, selectedB.arm1),
                    ComparisonItem("BRAZO 2", "cm", selectedA.arm2, selectedB.arm2),
                    ComparisonItem("ABDOMEN", "cm", selectedA.abdomen, selectedB.abdomen),
                    ComparisonItem("GLÚTEO", "cm", selectedA.glutes, selectedB.glutes),
                    ComparisonItem("MUSLO 1", "cm", selectedA.thigh1, selectedB.thigh1),
                    ComparisonItem("MUSLO 2", "cm", selectedA.thigh2, selectedB.thigh2),
                    ComparisonItem("PANTORRILLA 1", "cm", selectedA.calf1, selectedB.calf1),
                    ComparisonItem("PANTORRILLA 2", "cm", selectedA.calf2, selectedB.calf2),
                    ComparisonItem("PIERNA 1", "cm", selectedA.leg1, selectedB.leg1),
                    ComparisonItem("PIERNA 2", "cm", selectedA.leg2, selectedB.leg2)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comparisonFields.size) { index ->
                        val item = comparisonFields[index]
                        ComparisonRowCard(item = item)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaElectricBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Cerrar Comparación", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

private data class ComparisonItem(
    val label: String,
    val unit: String,
    val valueA: Double?,
    val valueB: Double?
)

@Composable
private fun ComparisonRowCard(item: ComparisonItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = NovaBrightBlue,
                        fontSize = 11.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val strA = item.valueA?.let { "$it ${item.unit}" } ?: "Sin registro"
                    val strB = item.valueB?.let { "$it ${item.unit}" } ?: "Sin registro"

                    Text(
                        text = strA,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (item.valueA != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = NovaBrightBlue
                    )
                    Text(
                        text = strB,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (item.valueB != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            // Difference delta
            if (item.valueA != null && item.valueB != null) {
                val delta = item.valueB - item.valueA
                val deltaFormatted = String.format(Locale.US, "%.1f", delta)
                val sign = if (delta > 0) "+$deltaFormatted" else deltaFormatted
                val badgeColor = when {
                    delta < 0 -> Color(0xFF10B981) // Green / reduction
                    delta > 0 -> NovaBrightBlue // Blue / gain
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "$sign ${item.unit}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = badgeColor
                    )
                }
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}
