package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.BodyMeasurementEntity
import com.example.data.ClientEntity
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BodyMeasurementsView(
    client: ClientEntity,
    measurements: List<BodyMeasurementEntity>,
    onAddMeasurementClick: () -> Unit,
    onDeleteMeasurementClick: (BodyMeasurementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var measurementToDelete by remember { mutableStateOf<BodyMeasurementEntity?>(null) }
    var measurementToInspect by remember { mutableStateOf<BodyMeasurementEntity?>(null) }
    var showCompareDialog by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Action Buttons Row: + NUEVA MEDICIÓN & COMPARAR MEDICIONES
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAddMeasurementClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NovaElectricBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
                    .testTag("btn_add_measurement")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("+ NUEVA MEDICIÓN", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                }
            }

            if (measurements.size >= 2) {
                OutlinedButton(
                    onClick = { showCompareDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("btn_compare_measurements"),
                    border = BorderStroke(1.dp, NovaBrightBlue)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = null, tint = NovaBrightBlue, modifier = Modifier.size(18.dp))
                        Text(
                            "COMPARAR",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = NovaBrightBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // History count label
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HISTORIAL DE MEDICIONES (${measurements.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (measurements.isNotEmpty()) {
                Text(
                    text = "Toca para abrir detalle",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = NovaBrightBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (measurements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No hay mediciones registradas aún",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Toca '+ NUEVA MEDICIÓN' para registrar los valores corporales del cliente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Evolution Summary Card (if at least 2 measurements exist)
                if (measurements.size >= 2) {
                    item {
                        val latest = measurements.first()
                        val initial = measurements.last()
                        EvolutionSummaryCard(
                            latest = latest,
                            baseline = initial,
                            dateFormat = dateFormat
                        )
                    }
                }

                // List of Measurement entries
                itemsIndexed(measurements, key = { _, item -> item.id }) { index, measurement ->
                    val previousMeasurement = measurements.getOrNull(index + 1)
                    MeasurementHistoryCard(
                        measurement = measurement,
                        previousMeasurement = previousMeasurement,
                        index = measurements.size - index,
                        dateFormat = dateFormat,
                        onClick = { measurementToInspect = measurement },
                        onDeleteClick = { measurementToDelete = measurement }
                    )
                }
            }
        }
    }

    // Inspect measurement dialog
    measurementToInspect?.let { item ->
        MeasurementDetailDialog(
            client = client,
            measurement = item,
            onDismiss = { measurementToInspect = null },
            onDelete = {
                measurementToDelete = item
                measurementToInspect = null
            }
        )
    }

    // Compare measurements dialog
    if (showCompareDialog && measurements.size >= 2) {
        MeasurementCompareDialog(
            client = client,
            measurements = measurements,
            onDismiss = { showCompareDialog = false }
        )
    }

    // Delete measurement dialog
    measurementToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { measurementToDelete = null },
            title = { Text("Eliminar Medición") },
            text = { Text("¿Deseas eliminar la medición del ${dateFormat.format(Date(item.date))}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMeasurementClick(item)
                        measurementToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaRed)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { measurementToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EvolutionSummaryCard(
    latest: BodyMeasurementEntity,
    baseline: BodyMeasurementEntity,
    dateFormat: SimpleDateFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NovaElectricBlue.copy(alpha = 0.12f)),
        border = BorderStroke(1.dp, NovaElectricBlue.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = NovaBrightBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "EVOLUCIÓN GENERAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = NovaBrightBlue
                    )
                }
                Text(
                    text = "${dateFormat.format(Date(baseline.date))} ➔ ${dateFormat.format(Date(latest.date))}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (latest.weight != null && baseline.weight != null) {
                    val diff = latest.weight - baseline.weight
                    EvolutionDeltaBadge(
                        label = "Peso",
                        value = "${latest.weight} kg",
                        delta = diff,
                        unit = "kg",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (latest.abdomen != null && baseline.abdomen != null) {
                    val diff = latest.abdomen - baseline.abdomen
                    EvolutionDeltaBadge(
                        label = "Abdomen",
                        value = "${latest.abdomen} cm",
                        delta = diff,
                        unit = "cm",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (latest.chest != null && baseline.chest != null) {
                    val diff = latest.chest - baseline.chest
                    EvolutionDeltaBadge(
                        label = "Pecho",
                        value = "${latest.chest} cm",
                        delta = diff,
                        unit = "cm",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EvolutionDeltaBadge(
    label: String,
    value: String,
    delta: Double,
    unit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
            val deltaStr = if (delta > 0) "+%.1f %s".format(delta, unit) else "%.1f %s".format(delta, unit)
            val deltaColor = if (delta < 0) NovaGreen else if (delta > 0) NovaBrightBlue else MaterialTheme.colorScheme.onSurfaceVariant
            Text(
                text = deltaStr,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                color = deltaColor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeasurementHistoryCard(
    measurement: BodyMeasurementEntity,
    previousMeasurement: BodyMeasurementEntity?,
    index: Int,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Medición # & Date & Delete Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NovaElectricBlue.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "MEDICIÓN #$index",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp
                            ),
                            color = NovaBrightBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = dateFormat.format(Date(measurement.date)),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Medición",
                        tint = NovaRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Grid of measurement values
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                measurement.weight?.let {
                    MeasurementChip(
                        name = "PESO",
                        value = "$it kg",
                        delta = previousMeasurement?.weight?.let { prev -> it - prev },
                        unit = "kg"
                    )
                }
                measurement.chest?.let {
                    MeasurementChip(
                        name = "PECHO",
                        value = "$it cm",
                        delta = previousMeasurement?.chest?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.arm1?.let {
                    MeasurementChip(
                        name = "BRAZO 1",
                        value = "$it cm",
                        delta = previousMeasurement?.arm1?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.arm2?.let {
                    MeasurementChip(
                        name = "BRAZO 2",
                        value = "$it cm",
                        delta = previousMeasurement?.arm2?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.abdomen?.let {
                    MeasurementChip(
                        name = "ABDOMEN",
                        value = "$it cm",
                        delta = previousMeasurement?.abdomen?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.glutes?.let {
                    MeasurementChip(
                        name = "GLÚTEO",
                        value = "$it cm",
                        delta = previousMeasurement?.glutes?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.thigh1?.let {
                    MeasurementChip(
                        name = "MUSLO 1",
                        value = "$it cm",
                        delta = previousMeasurement?.thigh1?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.thigh2?.let {
                    MeasurementChip(
                        name = "MUSLO 2",
                        value = "$it cm",
                        delta = previousMeasurement?.thigh2?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.calf1?.let {
                    MeasurementChip(
                        name = "PANTORRILLA 1",
                        value = "$it cm",
                        delta = previousMeasurement?.calf1?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.calf2?.let {
                    MeasurementChip(
                        name = "PANTORRILLA 2",
                        value = "$it cm",
                        delta = previousMeasurement?.calf2?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.leg1?.let {
                    MeasurementChip(
                        name = "PIERNA 1",
                        value = "$it cm",
                        delta = previousMeasurement?.leg1?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
                measurement.leg2?.let {
                    MeasurementChip(
                        name = "PIERNA 2",
                        value = "$it cm",
                        delta = previousMeasurement?.leg2?.let { prev -> it - prev },
                        unit = "cm"
                    )
                }
            }

            if (measurement.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nota: ${measurement.notes}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MeasurementChip(
    name: String,
    value: String,
    delta: Double? = null,
    unit: String = ""
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (delta != null && delta != 0.0) {
                val deltaStr = if (delta > 0) "+%.1f".format(delta) else "%.1f".format(delta)
                val deltaColor = if (delta < 0) NovaGreen else NovaBrightBlue
                Text(
                    text = deltaStr,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = deltaColor
                )
            }
        }
    }
}
