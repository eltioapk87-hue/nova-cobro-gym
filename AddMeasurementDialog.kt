package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BodyMeasurementEntity
import com.example.data.ClientEntity
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue

@Composable
fun AddMeasurementDialog(
    client: ClientEntity,
    onDismiss: () -> Unit,
    onConfirm: (BodyMeasurementEntity) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var arm1 by remember { mutableStateOf("") }
    var arm2 by remember { mutableStateOf("") }
    var abdomen by remember { mutableStateOf("") }
    var glutes by remember { mutableStateOf("") }
    var thigh1 by remember { mutableStateOf("") }
    var thigh2 by remember { mutableStateOf("") }
    var calf1 by remember { mutableStateOf("") }
    var calf2 by remember { mutableStateOf("") }
    var leg1 by remember { mutableStateOf("") }
    var leg2 by remember { mutableStateOf("") }

    // Plan Semanal
    var mondayPlan by remember { mutableStateOf("") }
    var tuesdayPlan by remember { mutableStateOf("") }
    var wednesdayPlan by remember { mutableStateOf("") }
    var thursdayPlan by remember { mutableStateOf("") }
    var fridayPlan by remember { mutableStateOf("") }
    var saturdayPlan by remember { mutableStateOf("") }

    var notes by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(720.dp)
                .padding(vertical = 12.dp)
                .testTag("add_measurement_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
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
                                    imageVector = Icons.Default.Straighten,
                                    contentDescription = null,
                                    tint = NovaBrightBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "MEDIDAS Y PLAN SEMANAL",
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

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable measurements and weekly plan form
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // SECCIÓN: MEDIDAS CORPORALES
                    item {
                        Text(
                            text = "MEDIDAS CORPORALES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                fontSize = 11.sp
                            ),
                            color = NovaBrightBlue,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }

                    // 1. PESO
                    item {
                        MeasurementInputField(
                            modifier = Modifier.fillMaxWidth(),
                            label = "PESO",
                            unit = "kg",
                            value = weight,
                            onValueChange = { weight = it }
                        )
                    }

                    // 2. PECHO
                    item {
                        MeasurementInputField(
                            modifier = Modifier.fillMaxWidth(),
                            label = "PECHO",
                            unit = "cm",
                            value = chest,
                            onValueChange = { chest = it }
                        )
                    }

                    // 3. BRAZO
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "BRAZO 1",
                                unit = "cm",
                                value = arm1,
                                onValueChange = { arm1 = it }
                            )
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "BRAZO 2",
                                unit = "cm",
                                value = arm2,
                                onValueChange = { arm2 = it }
                            )
                        }
                    }

                    // 4. ABDOMEN
                    item {
                        MeasurementInputField(
                            modifier = Modifier.fillMaxWidth(),
                            label = "ABDOMEN",
                            unit = "cm",
                            value = abdomen,
                            onValueChange = { abdomen = it }
                        )
                    }

                    // 5. GLÚTEO
                    item {
                        MeasurementInputField(
                            modifier = Modifier.fillMaxWidth(),
                            label = "GLÚTEO",
                            unit = "cm",
                            value = glutes,
                            onValueChange = { glutes = it }
                        )
                    }

                    // 6. MUSLO
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "MUSLO 1",
                                unit = "cm",
                                value = thigh1,
                                onValueChange = { thigh1 = it }
                            )
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "MUSLO 2",
                                unit = "cm",
                                value = thigh2,
                                onValueChange = { thigh2 = it }
                            )
                        }
                    }

                    // 7. PANTORRILLA
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "PANTORRILLA 1",
                                unit = "cm",
                                value = calf1,
                                onValueChange = { calf1 = it }
                            )
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "PANTORRILLA 2",
                                unit = "cm",
                                value = calf2,
                                onValueChange = { calf2 = it }
                            )
                        }
                    }

                    // 8. PIERNA
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "PIERNA 1",
                                unit = "cm",
                                value = leg1,
                                onValueChange = { leg1 = it }
                            )
                            MeasurementInputField(
                                modifier = Modifier.weight(1f),
                                label = "PIERNA 2",
                                unit = "cm",
                                value = leg2,
                                onValueChange = { leg2 = it }
                            )
                        }
                    }

                    // SECCIÓN: PLAN SEMANAL
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = NovaElectricBlue.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, NovaBrightBlue.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EventNote,
                                    contentDescription = null,
                                    tint = NovaBrightBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "PLAN SEMANAL",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Lunes a Sábado • Domingo descanso",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NovaBrightBlue
                                    )
                                }
                            }
                        }
                    }

                    // LUNES
                    item {
                        DayPlanInputField(
                            day = "LUNES",
                            value = mondayPlan,
                            onValueChange = { mondayPlan = it },
                            placeholder = "Ej: Pecho y tríceps..."
                        )
                    }

                    // MARTES
                    item {
                        DayPlanInputField(
                            day = "MARTES",
                            value = tuesdayPlan,
                            onValueChange = { tuesdayPlan = it },
                            placeholder = "Ej: Espalda y bíceps..."
                        )
                    }

                    // MIÉRCOLES
                    item {
                        DayPlanInputField(
                            day = "MIÉRCOLES",
                            value = wednesdayPlan,
                            onValueChange = { wednesdayPlan = it },
                            placeholder = "Ej: Pierna y pantorrilla..."
                        )
                    }

                    // JUEVES
                    item {
                        DayPlanInputField(
                            day = "JUEVES",
                            value = thursdayPlan,
                            onValueChange = { thursdayPlan = it },
                            placeholder = "Ej: Hombro y trapecio..."
                        )
                    }

                    // VIERNES
                    item {
                        DayPlanInputField(
                            day = "VIERNES",
                            value = fridayPlan,
                            onValueChange = { fridayPlan = it },
                            placeholder = "Ej: Brazo y abdomen..."
                        )
                    }

                    // SÁBADO
                    item {
                        DayPlanInputField(
                            day = "SÁBADO",
                            value = saturdayPlan,
                            onValueChange = { saturdayPlan = it },
                            placeholder = "Ej: Cardio y funcional..."
                        )
                    }

                    // OBSERVACIONES
                    item {
                        Text(
                            text = "OBSERVACIONES (OPCIONAL)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            ),
                            color = NovaBrightBlue,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = { Text("Ej: Control de rutina, mejor definición...", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NovaBrightBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancelar", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    Button(
                        onClick = {
                            val measurement = BodyMeasurementEntity(
                                clientId = client.id,
                                date = System.currentTimeMillis(),
                                weight = weight.toDoubleOrNull(),
                                chest = chest.toDoubleOrNull(),
                                arm1 = arm1.toDoubleOrNull(),
                                arm2 = arm2.toDoubleOrNull(),
                                abdomen = abdomen.toDoubleOrNull(),
                                glutes = glutes.toDoubleOrNull(),
                                thigh1 = thigh1.toDoubleOrNull(),
                                thigh2 = thigh2.toDoubleOrNull(),
                                calf1 = calf1.toDoubleOrNull(),
                                calf2 = calf2.toDoubleOrNull(),
                                leg1 = leg1.toDoubleOrNull(),
                                leg2 = leg2.toDoubleOrNull(),
                                mondayPlan = mondayPlan.trim(),
                                tuesdayPlan = tuesdayPlan.trim(),
                                wednesdayPlan = wednesdayPlan.trim(),
                                thursdayPlan = thursdayPlan.trim(),
                                fridayPlan = fridayPlan.trim(),
                                saturdayPlan = saturdayPlan.trim(),
                                notes = notes.trim()
                            )
                            onConfirm(measurement)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NovaElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("btn_save_measurement"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "GUARDAR REGISTRO",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MeasurementInputField(
    modifier: Modifier = Modifier,
    label: String,
    unit: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { input ->
                        // Accept decimal numbers with dots or commas
                        if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                            onValueChange(input.replace(',', '.'))
                        }
                    },
                    placeholder = {
                        Text(
                            "0.0",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaBrightBlue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(6.dp)
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = NovaBrightBlue
                    )
                )
            }
        }
    }
}

@Composable
fun DayPlanInputField(
    day: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = NovaElectricBlue.copy(alpha = 0.15f)
            ) {
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        color = NovaBrightBlue
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        placeholder,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NovaBrightBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(6.dp)
            )
        }
    }
}
