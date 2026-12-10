package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SantoDomingoTime
import com.example.ui.NovaCobroUiState
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaCyanGlow
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen

object PrivacyLinks {
    const val PRIVACY_POLICY_URL = "https://bespoke-kelpie-57af18.netlify.app/"
    const val DATA_DELETION_URL = "https://bespoke-kelpie-57af18.netlify.app/delete-account.html"
}

@Composable
fun SettingsScreen(
    uiState: NovaCobroUiState,
    onSaveGymName: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onExportLocalBackup: () -> Unit = {},
    onRestoreLocalBackup: () -> Unit = {},
    onShareLocalBackup: () -> Unit = {},
    onOpenExternalUrl: ((String) -> Unit)? = null,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var gymNameInput by remember(uiState.gymName) { mutableStateOf(uiState.gymName) }

    val privacyPolicyUrl = stringResource(id = R.string.privacy_policy_url)
    val dataDeletionUrl = stringResource(id = R.string.data_deletion_url)

    fun openUrlInBrowser(url: String) {
        if (onOpenExternalUrl != null) {
            onOpenExternalUrl(url)
            return
        }
        openExternalBrowserUrl(
            context = context,
            url = url,
            onError = { onShowMessage("No se encontró un navegador para abrir el enlace.") }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = NovaBrightBlue,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "CONFIGURACIÓN",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Card 1: Independent Local JSON Backup & Restore (Works 100% Offline, No Google / Firebase)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_local_backup"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, NovaGreen.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SaveAlt,
                            contentDescription = "Copia de seguridad local",
                            tint = NovaGreen
                        )
                        Column {
                            Text(
                                text = "COPIA DE SEGURIDAD LOCAL",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Archivo JSON manual • Sin registro ni Internet",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = NovaGreen
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NovaGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, NovaGreen)
                    ) {
                        Text(
                            text = "SIEMPRE ACTIVA",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = NovaGreen
                        )
                    }
                }

                Text(
                    text = "Guarda todos tus clientes, teléfonos, pagos, facturas, vencimientos, mediciones corporales, historiales, rutinas y recordatorios en un archivo .json en Descargas o Documentos. Sobrevive si desinstalas la aplicación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // ESTADO DE COPIA DE SEGURIDAD
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_backup_status_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Estado de copia de seguridad",
                                tint = NovaBrightBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ESTADO DE COPIA DE SEGURIDAD",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (uiState.lastLocalBackupTimestamp > 0L) {
                            val dateFmt = SantoDomingoTime.formatDateTime(uiState.lastLocalBackupTimestamp)
                            Text(
                                text = "Última copia: $dateFmt",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (uiState.lastLocalBackupLocation.isNotBlank()) {
                                Text(
                                    text = "Guardada en: ${uiState.lastLocalBackupLocation}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = NovaBrightBlue
                                )
                            }
                            if (uiState.lastLocalBackupSummary.isNotBlank()) {
                                Text(
                                    text = uiState.lastLocalBackupSummary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "Aún no se ha exportado ninguna copia local en este dispositivo.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // EXPORTAR COPIA DE SEGURIDAD
                Button(
                    onClick = onExportLocalBackup,
                    enabled = !uiState.isLocalBackupBusy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_export_local_backup")
                ) {
                    if (uiState.isLocalBackupBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Procesando copia local...", style = MaterialTheme.typography.labelMedium)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Exportar copia de seguridad", modifier = Modifier.size(18.dp))
                            Text(
                                text = "EXPORTAR COPIA DE SEGURIDAD",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }

                // RESTAURAR COPIA DE SEGURIDAD
                OutlinedButton(
                    onClick = onRestoreLocalBackup,
                    enabled = !uiState.isLocalBackupBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NovaAmber),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_restore_local_backup")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = "Restaurar copia de seguridad", modifier = Modifier.size(18.dp))
                        Text(
                            text = "RESTAURAR COPIA DE SEGURIDAD",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // COMPARTIR POR WHATSAPP / BLUETOOTH
                OutlinedButton(
                    onClick = onShareLocalBackup,
                    enabled = !uiState.isLocalBackupBusy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_share_local_backup")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir copia de seguridad", modifier = Modifier.size(18.dp))
                        Text(
                            text = "COMPARTIR POR WHATSAPP / BLUETOOTH",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Card 2: Gym / Business Name Customizer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Business, contentDescription = null, tint = NovaBrightBlue)
                    Text(
                        text = "NOMBRE DEL GIMNASIO / NEGOCIO",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Personaliza el nombre que aparece en encabezados, reportes y comprobantes de pago compartidos con los clientes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = gymNameInput,
                    onValueChange = { gymNameInput = it },
                    placeholder = { Text("Ej: Nova Cobro / Gimnasio Titán") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_settings_gym_name"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Button(
                    onClick = { onSaveGymName(gymNameInput) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_save_gym_name")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("GUARDAR NOMBRE", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Card 3: Theme Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = if (uiState.isDarkMode) NovaCyanGlow else NovaAmber
                        )
                        Column {
                            Text(
                                text = "TEMA VISUAL",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.isDarkMode) "Modo Azul Profundo (Oscuro)" else "Modo Claro Plata",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = uiState.isDarkMode,
                        onCheckedChange = { onToggleTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NovaCyanGlow,
                            checkedTrackColor = NovaElectricBlue
                        ),
                        modifier = Modifier.testTag("settings_theme_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0A192F),
                        border = BorderStroke(
                            if (uiState.isDarkMode) 2.dp else 1.dp,
                            if (uiState.isDarkMode) NovaCyanGlow else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clickable { if (!uiState.isDarkMode) onToggleTheme() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = NovaCyanGlow, modifier = Modifier.size(18.dp))
                            Text("🌙 Oscuro", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(
                            if (!uiState.isDarkMode) 2.dp else 1.dp,
                            if (!uiState.isDarkMode) NovaElectricBlue else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clickable { if (uiState.isDarkMode) onToggleTheme() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.LightMode, contentDescription = null, tint = NovaAmber, modifier = Modifier.size(18.dp))
                            Text("☀️ Claro", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        }
                    }
                }
            }
        }

        // Card 4: Privacy Policy & Data Deletion / Correction Links (Netlify)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_privacy_links"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, NovaBrightBlue.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Policy,
                        contentDescription = "Privacidad y datos",
                        tint = NovaBrightBlue
                    )
                    Text(
                        text = "PRIVACIDAD Y DATOS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Todos tus registros administrativos (clientes, pagos, mediciones y recordatorios) se almacenan únicamente en la base de datos local de tu dispositivo, sin cuentas ni registro obligatorio. La aplicación muestra anuncios mediante Google AdMob y Start.io.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = { openUrlInBrowser(privacyPolicyUrl) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NovaBrightBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaBrightBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_privacy_policy")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PrivacyTip,
                                contentDescription = "Política de privacidad",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "POLÍTICA DE PRIVACIDAD",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Abrir en navegador",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { openUrlInBrowser(dataDeletionUrl) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_data_deletion_info")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Policy,
                                contentDescription = "Eliminación y corrección de datos",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ELIMINACIÓN Y CORRECCIÓN DE DATOS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Abrir en navegador",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Card 5: App Branding & Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.nova_cobro_icon_1788034513146),
                    contentDescription = "Logo NOVA COBRO GYM",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column {
                    Text(
                        text = "NOVA COBRO GYM",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Versión 2.2 • Edición Local Independiente",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = NovaBrightBlue
                    )
                    Text(
                        text = "Control local de clientes, mensualidades, cobros manuales, comprobantes y mediciones.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

fun openExternalBrowserUrl(
    context: Context,
    url: String,
    onError: () -> Unit = {}
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    }
}
