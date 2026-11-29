package com.pulseloop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.pulseloop.R
import com.pulseloop.data.PulseLoopDatabase
import com.pulseloop.data.entity.DeviceEntity
import com.pulseloop.grafana.GrafanaCloudExporter
import com.pulseloop.grafana.GrafanaCloudPrefsStore
import com.pulseloop.grafana.GrafanaLineProtocol
import com.pulseloop.mqtt.MqttDiscovery
import com.pulseloop.mqtt.MqttPrefs
import com.pulseloop.ui.components.DeviceHeroStatus
import com.pulseloop.ui.theme.PulseColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GrafanaCloudSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { GrafanaCloudPrefsStore.get(context) }
    val initialPrefs = remember { store.current }
    val prefs by store.state.collectAsState()

    var endpointUrl by remember { mutableStateOf(initialPrefs.endpointUrl) }
    var username by remember { mutableStateOf(initialPrefs.username) }
    var token by remember { mutableStateOf("") }
    var savedToken by remember { mutableStateOf("") }
    var tokenVisible by remember { mutableStateOf(false) }

    var pairedDevice by remember { mutableStateOf<DeviceEntity?>(null) }
    var busy by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(Unit) {
        val loadedToken = withContext(Dispatchers.IO) { store.getToken() }
        token = loadedToken
        savedToken = loadedToken
        pairedDevice = withContext(Dispatchers.IO) {
            PulseLoopDatabase.getInstance(context).deviceDao().currentReal()
        }
    }

    fun draftValid(): Boolean = endpointUrl.trim().let {
        it.startsWith("https://") || it.startsWith("http://")
    }

    fun saveDraftPrefs() {
        val trimmedUrl = endpointUrl.trim()
        val trimmedUser = username.trim()
        store.update {
            it.copy(endpointUrl = trimmedUrl, username = trimmedUser)
        }
        store.setToken(token)
        savedToken = token
    }

    fun launchAction(saveFirst: Boolean = true, block: suspend () -> Pair<String, Boolean>) {
        if (saveFirst) saveDraftPrefs()
        scope.launch {
            busy = true
            feedback = null
            feedback = try {
                withContext(Dispatchers.IO) { block() }
            } finally {
                busy = false
            }
        }
    }

    val deviceSlug = pairedDevice?.let {
        MqttDiscovery.resolveDeviceIdentity(it, MqttPrefs()).slug
    } ?: "ring"
    val metricPreview = "${GrafanaLineProtocol.MEASUREMENT}_heart_rate{device=\"$deviceSlug\"}"

    val hasDraftChanges = endpointUrl.trim() != prefs.endpointUrl ||
        username.trim() != prefs.username ||
        token != savedToken

    SettingsSubScreen(title = stringResource(R.string.grafana_title), onBack = onBack) {
        Text(
            text = stringResource(R.string.grafana_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = PulseColors.textSecondary,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.grafana_enable_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Switch(
                        checked = prefs.enabled,
                        onCheckedChange = { enable ->
                            if (enable && draftValid()) saveDraftPrefs()
                            store.update { it.copy(enabled = enable) }
                        },
                    )
                }
                val isReady = prefs.enabled && prefs.endpointUrl.trim().let {
                    it.startsWith("https://") || it.startsWith("http://")
                }
                Text(
                    text = stringResource(
                        when {
                            isReady -> R.string.grafana_status_enabled
                            prefs.enabled -> R.string.grafana_status_incomplete
                            else -> R.string.grafana_status_disabled
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        isReady -> PulseColors.success
                        prefs.enabled -> PulseColors.warning
                        else -> PulseColors.textSecondary
                    },
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.grafana_endpoint_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = { endpointUrl = it },
                    label = { Text(stringResource(R.string.grafana_url_label)) },
                    placeholder = { Text(stringResource(R.string.grafana_url_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.grafana_url_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseColors.textSecondary,
                )
                if (endpointUrl.trim().startsWith("http://")) {
                    Text(
                        text = stringResource(R.string.grafana_cleartext_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = PulseColors.warning,
                    )
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.grafana_username_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text(stringResource(R.string.grafana_token_label)) },
                    singleLine = true,
                    visualTransformation = if (tokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { tokenVisible = !tokenVisible }) {
                            Icon(
                                imageVector = if (tokenVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(R.string.action_toggle_visibility),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.grafana_metric_preview, metricPreview),
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseColors.textSecondary,
                )
                Button(
                    onClick = {
                        saveDraftPrefs()
                        feedback = context.getString(R.string.grafana_saved_feedback) to false
                    },
                    enabled = !busy && hasDraftChanges,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.grafana_save_button))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.grafana_actions_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(
                    onClick = {
                        launchAction {
                            when (val res = GrafanaCloudExporter.publishNow(context)) {
                                is GrafanaCloudExporter.Result.Success ->
                                    context.getString(R.string.grafana_send_success, res.fieldCount) to false
                                is GrafanaCloudExporter.Result.Failure ->
                                    res.reason to true
                                is GrafanaCloudExporter.Result.Skipped ->
                                    context.getString(R.string.grafana_send_skipped) to false
                            }
                        }
                    },
                    enabled = !busy && draftValid(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.grafana_send_now))
                }
                if (busy) {
                    Text(
                        text = stringResource(R.string.grafana_send_progress),
                        style = MaterialTheme.typography.bodySmall,
                        color = PulseColors.textSecondary,
                    )
                }
                feedback?.let { (message, isError) ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) PulseColors.danger else PulseColors.success,
                    )
                }
                val lastPublishAt = prefs.lastPublishAt
                if (lastPublishAt != null) {
                    Text(
                        text = stringResource(
                            R.string.grafana_last_publish,
                            DeviceHeroStatus.relativeShort(lastPublishAt, System.currentTimeMillis()),
                            prefs.lastPublishSummary ?: "",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = PulseColors.textSecondary,
                    )
                }
                val lastError = prefs.lastError
                if (lastError != null) {
                    Text(
                        text = stringResource(R.string.grafana_last_error, lastError),
                        style = MaterialTheme.typography.bodySmall,
                        color = PulseColors.danger,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
