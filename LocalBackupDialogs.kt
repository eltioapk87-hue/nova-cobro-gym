package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SantoDomingoTime
import com.example.ui.PendingLocalRestore
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaGreen

@Composable
fun LocalBackupRestoreConfirmationDialog(
    pendingRestore: PendingLocalRestore,
    isBusy: Boolean,
    hasCurrentDataToBackup: Boolean,
    onBackupCurrentFirstClick: () -> Unit,
    onConfirmRestoreClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    val payload = pendingRestore.payload
    val backupDateText = if (payload.timestamp > 0L) {
        SantoDomingoTime.formatDateTime(payload.timestamp)
    } else {
        "Fecha no especificada"
    }

    AlertDialog(
        onDismissRequest = {
            if (!isBusy) onDismissClick()
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Restore,
                contentDescription = "Restaurar copia local",
                tint = NovaAmber
            )
        },
        title = {
            Text(
                text = "Restaurar copia local (.json)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "El archivo seleccionado fue validado correctamente. Al confirmar, se reemplazarán los registros actuales del dispositivo con el contenido de esta copia (sin duplicar clientes, pagos ni mediciones):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Archivo: ${pendingRestore.sourceLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NovaBrightBlue
                        )
                        Text(
                            text = "Negocio: ${payload.gymName} • Fecha: $backupDateText",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${payload.clients.size} clientes • ${payload.payments.size} pagos/facturas • ${payload.measurements.size} mediciones • ${payload.reminders.size} recordatorios",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (hasCurrentDataToBackup) {
                    OutlinedButton(
                        onClick = onBackupCurrentFirstClick,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_backup_before_local_restore")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Guardar copia actual primero",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Guardar copia de datos actuales primero",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (pendingRestore.hasBackedUpCurrentData) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Respaldo previo guardado",
                            tint = NovaGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Copia previa de tus datos actuales guardada.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NovaGreen
                        )
                    }
                }

                if (isBusy) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = NovaAmber,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Restaurando datos locales...",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = NovaAmber
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmRestoreClick,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NovaAmber,
                    contentColor = Color.Black
                ),
                modifier = Modifier.testTag("btn_confirm_local_restore")
            ) {
                Text("Sí, restaurar copia", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissClick,
                enabled = !isBusy,
                modifier = Modifier.testTag("btn_cancel_local_restore")
            ) {
                Text("Cancelar")
            }
        }
    )
}
