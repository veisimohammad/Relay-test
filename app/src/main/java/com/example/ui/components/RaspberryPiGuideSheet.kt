package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.UiStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPiLampColors
import kotlinx.coroutines.delay

private const val INSTALL_COMMANDS =
    "sudo apt install python3-websockets python3-gpiozero\npython3 server.py"

private val SERVER_PY_SNIPPET = """
#!/usr/bin/env python3
import asyncio, json, signal
import websockets
from gpiozero import OutputDevice

# Active-low 4-channel relay module (change to True for active-high)
ACTIVE_HIGH = False
HOST = "0.0.0.0"
PORT = 8765
LAMP_PINS = {1: 17, 2: 27, 3: 22, 4: 23}

relays = {}
clients = set()

def state_json():
    return json.dumps({
        "type": "state",
        "lamps": {str(k): bool(v.is_active) for k, v in relays.items()},
    })

async def broadcast():
    if clients:
        msg = state_json()
        await asyncio.gather(*(c.send(msg) for c in list(clients)), return_exceptions=True)

def handle_cmd(raw):
    try:
        data = json.loads(raw)
    except Exception:
        return False
    if not isinstance(data, dict):
        return False
    t = data.get("type")
    lid = data.get("id")
    valid_id = isinstance(lid, int) and not isinstance(lid, bool) and lid in relays
    if t == "toggle" and valid_id:
        relays[lid].toggle()
        return True
    if t == "set" and valid_id and isinstance(data.get("on"), bool):
        relays[lid].on() if data["on"] else relays[lid].off()
        return True
    if t == "all" and isinstance(data.get("on"), bool):
        for r in relays.values():
            r.on() if data["on"] else r.off()
        return True
    return False

async def handler(ws, *_):
    clients.add(ws)
    try:
        await ws.send(state_json())
        async for msg in ws:
            if isinstance(msg, str) and handle_cmd(msg):
                await broadcast()
    finally:
        clients.discard(ws)

async def main():
    for k, pin in LAMP_PINS.items():
        relays[k] = OutputDevice(pin, active_high=ACTIVE_HIGH, initial_value=False)
    stop = asyncio.Event()
    for s in (signal.SIGINT, signal.SIGTERM):
        asyncio.get_running_loop().add_signal_handler(s, stop.set)
    try:
        async with websockets.serve(handler, HOST, PORT, ping_interval=20, ping_timeout=10):
            await stop.wait()
    finally:
        for r in relays.values():
            r.off()
            r.close()

if __name__ == "__main__":
    asyncio.run(main())
""".trimIndent()

private data class WiringRow(val relay: String, val physical: String, val bcm: String)

private val WIRING_ROWS = listOf(
    WiringRow("VCC", "Pin 2 / 4", "5V"),
    WiringRow("GND", "Pin 6", "GND"),
    WiringRow("IN1", "Pin 11", "GPIO 17"),
    WiringRow("IN2", "Pin 13", "GPIO 27"),
    WiringRow("IN3", "Pin 15", "GPIO 22"),
    WiringRow("IN4", "Pin 16", "GPIO 23"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaspberryPiGuideSheet(
    strings: UiStrings,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extended = LocalPiLampColors.current
    val clipboard = LocalClipboardManager.current
    val view = LocalView.current

    var copiedInstall by remember { mutableStateOf(false) }
    var copiedServer by remember { mutableStateOf(false) }

    LaunchedEffect(copiedInstall) {
        if (copiedInstall) {
            delay(1800)
            copiedInstall = false
        }
    }
    LaunchedEffect(copiedServer) {
        if (copiedServer) {
            delay(1800)
            copiedServer = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.guideTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_guide_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet),
                    )
                }
            }

            // 220V Mains Safety Warning
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extended.safetyBg,
                border = BorderStroke(1.dp, extended.safetyBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = stringResource(R.string.cd_warning_icon),
                            tint = extended.safetyText,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.guideSafetyTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = extended.safetyText,
                        )
                    }
                    Text(
                        text = strings.guideSafetyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.safetyText,
                    )
                }
            }

            // Install command
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.guideInstallTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FilledTonalButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            clipboard.setText(AnnotatedString(INSTALL_COMMANDS))
                            copiedInstall = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("copy_install_cmd_button"),
                    ) {
                        Icon(
                            imageVector = if (copiedInstall) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_code),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copiedInstall) strings.copied else strings.copy)
                    }
                }
                CodeBlock(text = INSTALL_COMMANDS)
            }

            // GPIO Wiring Table
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.guideWiringTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text(
                                text = strings.colRelay,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = strings.colPhysical,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.2f),
                            )
                            Text(
                                text = strings.colBcm,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.2f),
                            )
                        }
                        WIRING_ROWS.forEach { row ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = row.relay,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = row.physical,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.2f),
                                )
                                Text(
                                    text = row.bcm,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1.2f),
                                )
                            }
                        }
                    }
                }
                Text(
                    text = strings.guideWiringNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Copyable server.py snippet
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.guideCodeTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FilledTonalButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            clipboard.setText(AnnotatedString(SERVER_PY_SNIPPET))
                            copiedServer = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("copy_server_py_button"),
                    ) {
                        Icon(
                            imageVector = if (copiedServer) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_code),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copiedServer) strings.copied else strings.copy)
                    }
                }
                CodeBlock(text = SERVER_PY_SNIPPET)
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CodeBlock(text: String) {
    val extended = LocalPiLampColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = extended.codeText,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(extended.codeBg)
                .horizontalScroll(rememberScrollState())
                .padding(14.dp),
        )
    }
}
