package com.multiemulan.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/** What the update window shows. Both apps drive the same model, so the flow looks the same on PC and on the phone. */
sealed interface UpdateState {
    data object Hidden : UpdateState
    data object Checking : UpdateState
    data class Available(val version: String, val current: String, val notes: String) : UpdateState
    data class Downloading(val version: String, val percent: Int) : UpdateState
    data class Ready(val version: String) : UpdateState
    data object NeedsPermission : UpdateState
    data object Installing : UpdateState
    data class UpToDate(val current: String) : UpdateState
    data class Failed(val message: String) : UpdateState
}

class UpdateModel {
    var state by mutableStateOf<UpdateState>(UpdateState.Hidden)
}

class UpdateActions(
    val download: () -> Unit,
    val install: () -> Unit,
    val openPermission: () -> Unit,
    val later: () -> Unit,
    val cancel: () -> Unit,
    val retry: () -> Unit,
)

@Composable
fun UpdateDialog(
    model: UpdateModel,
    actions: UpdateActions,
    shape: Shape,
    container: Color,
    label: TextStyle,
    readyText: String = "La descarga está verificada. La app se cerrará un momento para instalar la nueva versión y se abrirá sola.",
) {
    val s = model.state
    if (s is UpdateState.Hidden) return
    val title = when (s) {
        is UpdateState.Checking -> "Buscando actualizaciones"
        is UpdateState.Available -> "Actualización disponible"
        is UpdateState.Downloading -> "Descargando v${s.version}"
        is UpdateState.Ready -> "Actualización lista"
        is UpdateState.NeedsPermission -> "Permiso necesario"
        is UpdateState.Installing -> "Instalando"
        is UpdateState.UpToDate -> "Estás al día"
        is UpdateState.Failed -> "No se pudo actualizar"
        is UpdateState.Hidden -> ""
    }
    AlertDialog(
        shape = shape, containerColor = container,
        onDismissRequest = { if (s !is UpdateState.Downloading) actions.later() },
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                when (s) {
                    is UpdateState.Checking -> Text("Consultando las releases de GitHub…", style = label)
                    is UpdateState.Available -> {
                        Text("Versión ${s.version} (tienes la ${s.current}).", style = label)
                        if (s.notes.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(s.notes.trim().take(1200), style = label)
                        }
                    }
                    is UpdateState.Downloading -> {
                        if (s.percent in 0..100) {
                            LinearProgressIndicator(progress = { s.percent / 100f }, modifier = Modifier.fillMaxWidth())
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(if (s.percent >= 0) "${s.percent} %" else "Descargando…", style = label)
                    }
                    is UpdateState.Ready -> Text("Versión ${s.version}. $readyText", style = label)
                    is UpdateState.NeedsPermission -> Text(
                        "Android necesita tu permiso para instalar la actualización. Abre el permiso, activa «Permitir de esta fuente» y vuelve a esta pantalla.",
                        style = label,
                    )
                    is UpdateState.Installing -> Text("Esperando la confirmación del instalador del sistema…", style = label)
                    is UpdateState.UpToDate -> Text("Tienes la última versión publicada (${s.current}).", style = label)
                    is UpdateState.Failed -> Text(s.message, style = label)
                    is UpdateState.Hidden -> {}
                }
            }
        },
        confirmButton = {
            when (s) {
                is UpdateState.Available -> GlassAction(actions.download) { Text("Descargar e instalar") }
                is UpdateState.Downloading -> GlassAction(actions.cancel, Modifier, true, UiSound.Back) { Text("Cancelar") }
                is UpdateState.Ready -> GlassAction(actions.install) { Text("Instalar y reiniciar") }
                is UpdateState.NeedsPermission -> GlassAction(actions.openPermission) { Text("Abrir permiso") }
                is UpdateState.Failed -> GlassAction(actions.retry) { Text("Reintentar") }
                else -> GlassAction(actions.later, Modifier, true, UiSound.Back) { Text("Cerrar") }
            }
        },
        dismissButton = {
            when (s) {
                is UpdateState.Available, is UpdateState.Ready ->
                    GlassAction(actions.later, Modifier, true, UiSound.Back) { Text("Más tarde") }
                is UpdateState.NeedsPermission -> GlassAction(actions.install) { Text("Ya lo activé") }
                is UpdateState.Failed -> GlassAction(actions.later, Modifier, true, UiSound.Back) { Text("Cerrar") }
                else -> {}
            }
        },
    )
}
