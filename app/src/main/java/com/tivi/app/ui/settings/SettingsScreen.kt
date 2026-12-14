package com.tivi.app.ui.settings

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tivi.app.data.model.AppColorTheme
import com.tivi.app.data.model.DesignConfig
import com.tivi.app.data.model.EpgDesignMode
import com.tivi.app.data.model.PlayerOverlayDesign
import com.tivi.app.data.model.PlaylistConfig
import com.tivi.app.data.model.PlaylistType
import com.tivi.app.data.model.RemoteAction
import com.tivi.app.data.model.RemoteButton
import com.tivi.app.data.model.RemoteContext
import com.tivi.app.ui.components.GlassBadge
import com.tivi.app.ui.components.GlassPanel
import com.tivi.app.ui.components.TvActionButton
import com.tivi.app.ui.components.TvGlassPillItem
import com.tivi.app.ui.theme.TiViColors
import com.tivi.app.ui.theme.paletteFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsSection(val label: String) {
    PLAYLISTS("Wiedergabelisten"),
    EPG("EPG"),
    APPEARANCE("Optik"),
    PLAYBACK("Wiedergabe"),
    REMOTE("Fernbedienung"),
    STORAGE("Speicher & SMB"),
    ABOUT("Über TiVi")
}

@Composable
fun SettingsScreen(
    playlistConfig: PlaylistConfig,
    designConfig: DesignConfig,
    channelCount: Int,
    groupCount: Int,
    vodCount: Int,
    epgCount: Int,
    isLoading: Boolean,
    loadingProgress: String?,
    statusMessage: String?,
    remoteMappings: Map<RemoteContext, Map<RemoteButton, RemoteAction>>,
    onLoadPlaylist: (PlaylistConfig) -> Unit,
    onSyncPlaylist: () -> Unit,
    onUpdateDesign: ((DesignConfig) -> DesignConfig) -> Unit,
    onUpdateRemoteBinding: (RemoteContext, RemoteButton, RemoteAction) -> Unit,
    onResetRemoteContext: (RemoteContext) -> Unit,
    onPreviewReminder: () -> Unit,
    modifier: Modifier = Modifier,
    isOverlay: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    var activeSection by remember { mutableStateOf(SettingsSection.PLAYLISTS) }
    var overlayDetail by remember(isOverlay) { mutableStateOf(false) }

    if (isOverlay) {
        val firstSectionFocus = remember { FocusRequester() }
        val detailBackFocus = remember { FocusRequester() }
        BackHandler(enabled = overlayDetail) { overlayDetail = false }
        LaunchedEffect(overlayDetail) {
            kotlinx.coroutines.delay(100)
            if (overlayDetail) {
                runCatching { detailBackFocus.requestFocus() }
            } else {
                runCatching { firstSectionFocus.requestFocus() }
            }
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    val native = event.nativeKeyEvent
                    if (!overlayDetail && native.action == KeyEvent.ACTION_DOWN && native.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        onDismiss()
                        true
                    } else false
                }
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.44f to Color.Transparent,
                            0.68f to Color(0x66070B11),
                            1.0f to Color(0xB8070B11)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(405.dp)
                    .fillMaxHeight()
                    .background(Color(0xF5101722))
                    .padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                if (!overlayDetail) {
                    Text(
                        text = "Einstellungen",
                        color = TiViColors.TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 8.dp, bottom = 16.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SettingsSection.entries.forEachIndexed { index, section ->
                            val icon = when (section) {
                                SettingsSection.PLAYLISTS -> Icons.AutoMirrored.Rounded.PlaylistPlay
                                SettingsSection.EPG -> Icons.Rounded.Tv
                                SettingsSection.APPEARANCE -> Icons.Rounded.Palette
                                SettingsSection.PLAYBACK -> Icons.Rounded.PlayArrow
                                SettingsSection.REMOTE -> Icons.Rounded.SettingsRemote
                                SettingsSection.STORAGE -> Icons.Rounded.Folder
                                SettingsSection.ABOUT -> Icons.Rounded.Info
                            }
                            TvGlassPillItem(
                                text = section.label,
                                selected = section == activeSection,
                                onClick = {
                                    activeSection = section
                                    overlayDetail = true
                                },
                                icon = icon,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (index == 0) Modifier.focusRequester(firstSectionFocus) else Modifier),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Zurück: TV-Guide",
                        color = TiViColors.TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp, top = 14.dp)
                    )
                } else {
                    TvGlassPillItem(
                        text = "‹  Einstellungen",
                        selected = false,
                        onClick = { overlayDetail = false },
                        modifier = Modifier
                            .focusRequester(detailBackFocus)
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                    GlassPanel(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        cornerRadius = 12.dp,
                        backgroundColor = TiViColors.GlassSurfaceSubtle
                    ) {
                        when (activeSection) {
                            SettingsSection.PLAYLISTS -> PlaylistWizardPanel(
                                current = playlistConfig,
                                channelCount = channelCount,
                                groupCount = groupCount,
                                vodCount = vodCount,
                                epgCount = epgCount,
                                isLoading = isLoading,
                                loadingProgress = loadingProgress,
                                statusMessage = statusMessage,
                                onSubmit = onLoadPlaylist,
                                onSyncNow = onSyncPlaylist
                            )
                            SettingsSection.EPG,
                            SettingsSection.APPEARANCE,
                            SettingsSection.PLAYBACK -> DesignSettingsPanel(designConfig, onUpdateDesign, activeSection)
                            SettingsSection.REMOTE -> RemoteSettingsPanel(
                                remoteMappings = remoteMappings,
                                onUpdateBinding = onUpdateRemoteBinding,
                                onResetContext = onResetRemoteContext
                            )
                            SettingsSection.STORAGE -> StorageSmbPanel(onPreviewReminder = onPreviewReminder)
                            SettingsSection.ABOUT -> AboutPanel()
                        }
                    }
                }
            }
        }
        return
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Left frosted glass settings navigation
        GlassPanel(
            modifier = Modifier
                .width(245.dp)
                .fillMaxHeight(),
            cornerRadius = 24.dp,
            backgroundColor = TiViColors.GlassSurfaceSubtle
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "EINSTELLUNGEN",
                    color = TiViColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
                SettingsSection.entries.forEach { sec ->
                    val icon = when (sec) {
                        SettingsSection.PLAYLISTS -> Icons.AutoMirrored.Rounded.PlaylistPlay
                        SettingsSection.EPG -> Icons.Rounded.Tv
                        SettingsSection.APPEARANCE -> Icons.Rounded.Palette
                        SettingsSection.PLAYBACK -> Icons.Rounded.PlayArrow
                        SettingsSection.REMOTE -> Icons.Rounded.SettingsRemote
                        SettingsSection.STORAGE -> Icons.Rounded.Folder
                        SettingsSection.ABOUT -> Icons.Rounded.Info
                    }
                    TvGlassPillItem(
                        text = sec.label,
                        selected = sec == activeSection,
                        onClick = { activeSection = sec },
                        icon = icon,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Right panel content
        GlassPanel(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            cornerRadius = 24.dp,
            backgroundColor = TiViColors.GlassSurfaceSubtle
        ) {
            when (activeSection) {
                SettingsSection.PLAYLISTS -> PlaylistWizardPanel(
                    current = playlistConfig,
                    channelCount = channelCount,
                    groupCount = groupCount,
                    vodCount = vodCount,
                    epgCount = epgCount,
                    isLoading = isLoading,
                    loadingProgress = loadingProgress,
                    statusMessage = statusMessage,
                    onSubmit = onLoadPlaylist,
                    onSyncNow = onSyncPlaylist
                )
                SettingsSection.EPG,
                SettingsSection.APPEARANCE,
                SettingsSection.PLAYBACK -> DesignSettingsPanel(
                    design = designConfig,
                    onUpdateDesign = onUpdateDesign,
                    section = activeSection
                )
                SettingsSection.REMOTE -> RemoteSettingsPanel(
                    remoteMappings = remoteMappings,
                    onUpdateBinding = onUpdateRemoteBinding,
                    onResetContext = onResetRemoteContext
                )
                SettingsSection.STORAGE -> StorageSmbPanel(onPreviewReminder = onPreviewReminder)
                SettingsSection.ABOUT -> AboutPanel()
            }
        }
    }
}

@Composable
private fun PlaylistWizardPanel(
    current: PlaylistConfig,
    channelCount: Int,
    groupCount: Int,
    vodCount: Int,
    epgCount: Int,
    isLoading: Boolean,
    loadingProgress: String?,
    statusMessage: String?,
    onSubmit: (PlaylistConfig) -> Unit,
    onSyncNow: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    var selectedType by remember(current.type) { mutableStateOf(current.type) }
    var playlistName by remember(current.name) { mutableStateOf(current.name) }
    var m3uUrl by remember(current.m3uUrl) { mutableStateOf(current.m3uUrl) }
    var epgUrl by remember(current.epgUrl) { mutableStateOf(current.epgUrl) }
    var host by remember(current.xtreamHost) { mutableStateOf(current.xtreamHost) }
    var user by remember(current.xtreamUsername) { mutableStateOf(current.xtreamUsername) }
    var pass by remember(current.xtreamPassword) { mutableStateOf(current.xtreamPassword) }
    var xtreamFormat by remember(current.xtreamFormat) { mutableStateOf(current.xtreamFormat) }
    var autoSyncOnStart by remember(current.autoSyncOnStart) { mutableStateOf(current.autoSyncOnStart) }
    var loadEpg by remember(current.loadEpg) { mutableStateOf(current.loadEpg) }

    val syncFmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY) }

    fun Modifier.tvFieldEscape(): Modifier = onPreviewKeyEvent { ev ->
        val n = ev.nativeKeyEvent
        if (n.action == KeyEvent.ACTION_DOWN) {
            when (n.keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    keyboard?.hide()
                    focusManager.moveFocus(FocusDirection.Down)
                    true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                    keyboard?.hide()
                    focusManager.moveFocus(FocusDirection.Up)
                    true
                }
                else -> false
            }
        } else false
    }

    fun buildConfig(): PlaylistConfig = PlaylistConfig(
        type = selectedType,
        name = playlistName.trim().ifBlank { selectedType.label },
        m3uUrl = m3uUrl.trim(),
        epgUrl = epgUrl.trim(),
        xtreamHost = host.trim(),
        xtreamUsername = user.trim(),
        xtreamPassword = pass.trim(),
        xtreamFormat = xtreamFormat,
        autoSyncOnStart = autoSyncOnStart,
        loadEpg = loadEpg,
        lastSyncedMillis = current.lastSyncedMillis
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Playlist anlegen, bearbeiten & synchronisieren",
            color = TiViColors.TextPrimary,
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Current playlist overview card
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            backgroundColor = TiViColors.GlassSurfaceSubtle
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Aktiv: ${current.name} (${current.type.label})",
                        color = TiViColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$channelCount Live-Sender  •  $groupCount Gruppen  •  $vodCount Filme/Serien  •  $epgCount EPG",
                        color = TiViColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    if (current.lastSyncedMillis > 0L) {
                        Text(
                            text = "Zuletzt vollständig synchronisiert: ${syncFmt.format(Date(current.lastSyncedMillis))}",
                            color = TiViColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                TvActionButton(
                    text = if (isLoading) "Synchronisiert…" else "Aktualisieren",
                    icon = Icons.Rounded.Refresh,
                    onClick = { if (!isLoading) onSyncNow() }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlaylistType.entries.forEach { type ->
                TvGlassPillItem(
                    text = type.label,
                    selected = selectedType == type,
                    onClick = { selectedType = type }
                )
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = TiViColors.GlassSurface,
            unfocusedContainerColor = TiViColors.GlassSurfaceSubtle,
            focusedBorderColor = TiViColors.FocusWhite,
            unfocusedBorderColor = TiViColors.GlassBorder,
            focusedTextColor = TiViColors.TextPrimary,
            unfocusedTextColor = TiViColors.TextPrimary,
            cursorColor = TiViColors.FocusWhite
        )

        OutlinedTextField(
            value = playlistName,
            onValueChange = { playlistName = it },
            label = { Text("Playlist-Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().tvFieldEscape()
        )

        when (selectedType) {
            PlaylistType.M3U -> {
                OutlinedTextField(
                    value = m3uUrl,
                    onValueChange = { m3uUrl = it },
                    label = { Text("M3U / M3U8 / M3U.GZ URL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().tvFieldEscape()
                )
                OutlinedTextField(
                    value = epgUrl,
                    onValueChange = { epgUrl = it },
                    label = { Text("XMLTV EPG-URL (optional – sonst automatisch aus M3U)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboard?.hide()
                        focusManager.moveFocus(FocusDirection.Down)
                    }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().tvFieldEscape()
                )
            }
            PlaylistType.XTREAM -> {
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Server-URL (z. B. http://server:8080)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().tvFieldEscape()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = user,
                        onValueChange = { user = it },
                        label = { Text("Benutzername") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) }),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f).tvFieldEscape()
                    )
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        label = { Text("Passwort") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f).tvFieldEscape()
                    )
                }
                OutlinedTextField(
                    value = epgUrl,
                    onValueChange = { epgUrl = it },
                    label = { Text("Eigene XMLTV EPG-URL (leer lassen für Server-EPG)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboard?.hide()
                        focusManager.moveFocus(FocusDirection.Down)
                    }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().tvFieldEscape()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Stream-Format:", color = TiViColors.TextSecondary, fontSize = 13.sp)
                    TvGlassPillItem(
                        text = "HLS (.m3u8)",
                        selected = xtreamFormat == "m3u8",
                        onClick = { xtreamFormat = "m3u8" }
                    )
                    TvGlassPillItem(
                        text = "MPEG-TS (.ts)",
                        selected = xtreamFormat == "ts",
                        onClick = { xtreamFormat = "ts" }
                    )
                }
            }
            PlaylistType.DEMO -> {
                Text(
                    "Lädt sofort die vorinstallierten Demo-Sender, den EPG-Zeitplan sowie Demo-Filme & Serien.",
                    color = TiViColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        // Playlist sync options
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TvGlassPillItem(
                text = if (autoSyncOnStart) "✓ Auto-Sync beim Start" else "Auto-Sync beim Start: Aus",
                selected = autoSyncOnStart,
                onClick = { autoSyncOnStart = !autoSyncOnStart }
            )
            TvGlassPillItem(
                text = if (loadEpg) "✓ EPG komplett laden" else "EPG laden: Aus",
                selected = loadEpg,
                onClick = { loadEpg = !loadEpg }
            )
        }

        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TvActionButton(
                text = if (isLoading) "Lädt komplette Playlist…" else "Speichern & Komplett laden",
                primary = true,
                onClick = {
                    if (!isLoading) onSubmit(buildConfig())
                }
            )
            TvActionButton(
                text = "Jetzt synchronisieren",
                icon = Icons.Rounded.Refresh,
                onClick = {
                    if (!isLoading) onSubmit(buildConfig())
                }
            )
        }

        if (!loadingProgress.isNullOrBlank()) {
            Text(loadingProgress, color = TiViColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        if (!statusMessage.isNullOrBlank()) {
            Text(statusMessage, color = TiViColors.TextPrimary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun DesignSettingsPanel(
    design: DesignConfig,
    onUpdateDesign: ((DesignConfig) -> DesignConfig) -> Unit,
    section: SettingsSection
) {
    val title = when (section) {
        SettingsSection.EPG -> "TV-Guide & EPG"
        SettingsSection.APPEARANCE -> "Optik"
        SettingsSection.PLAYBACK -> "Wiedergabe"
        else -> "Design & Layout"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, color = TiViColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        when (section) {
            SettingsSection.EPG -> {
                Text("TV-Guide-Layout auswählen", color = TiViColors.TextSecondary, fontSize = 13.sp)
                Text("TV-GUIDE-DESIGN", color = TiViColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EpgDesignMode.entries.forEach { mode ->
                        val selected = design.epgDesign == mode
                        TvGlassPillItem(
                            text = mode.label,
                            selected = selected,
                            icon = if (selected) Icons.Rounded.Check else null,
                            onClick = { onUpdateDesign { it.copy(epgDesign = mode) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            SettingsSection.APPEARANCE -> {
                Text("Farbschema auswählen", color = TiViColors.TextSecondary, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppColorTheme.entries.forEach { theme ->
                        val selected = design.colorTheme == theme
                        val pal = paletteFor(theme)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(pal.accent)
                            )
                            TvGlassPillItem(
                                text = theme.label,
                                selected = selected,
                                icon = if (selected) Icons.Rounded.Check else null,
                                onClick = { onUpdateDesign { it.copy(colorTheme = theme) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            SettingsSection.PLAYBACK -> {
                Text("Player-Overlay und Vorschau", color = TiViColors.TextSecondary, fontSize = 13.sp)
                Text("PLAYER-OVERLAY", color = TiViColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerOverlayDesign.entries.forEach { overlay ->
                        val selected = design.playerOverlay == overlay
                        TvGlassPillItem(
                            text = overlay.label,
                            selected = selected,
                            icon = if (selected) Icons.Rounded.Check else null,
                            onClick = { onUpdateDesign { it.copy(playerOverlay = overlay) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Text("EPG-VORSCHAU", color = TiViColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                TvGlassPillItem(
                    text = if (design.livePreviewInEpg) "Live-Video im EPG: Ein" else "Live-Video im EPG: Aus",
                    selected = design.livePreviewInEpg,
                    onClick = { onUpdateDesign { it.copy(livePreviewInEpg = !it.livePreviewInEpg) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun StorageSmbPanel(onPreviewReminder: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Speicher, Backup & Overlays", color = TiViColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        SettingsInfoRow("Aufnahmeordner", "Vorbereitet für lokal / SMB-Netzlaufwerk")
        SettingsInfoRow("Senderlogos-Ordner", "Automatisch über M3U / Xtream geladen & zwischengespeichert")
        SettingsInfoRow("Backup & Wiederherstellen", "Playlist-Optionen, Design & Favoriten werden automatisch in DataStore gesichert")
        Spacer(Modifier.height(6.dp))
        TvActionButton(
            text = "Erinnerungs-Overlay testen",
            icon = Icons.Rounded.Notifications,
            onClick = onPreviewReminder
        )
    }
}

@Composable
private fun AboutPanel() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("TiVi für Android TV & Fire TV", color = TiViColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassBadge("Version 1.1.0")
            GlassBadge("100% Fernbedienung")
            GlassBadge("Komplett-Playlist")
            GlassBadge("Multi-Design UI")
        }
        Text(
            "Optimiert für Android TV, Google TV und Amazon Fire TV (ohne Touch). Lädt komplette M3U- & Xtream-Playlists ohne Kanal-Limit inkl. XMLTV-EPG, bietet 4 TV-Guide-Designs, 2 Player-Overlays und 5 Farbschemata.",
            color = TiViColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(4.dp))
        SettingsInfoRow("Live-Player (Standard)", "1× ◀ = Sender & EPG-Overlay  •  2× ◀ = Gruppen-Overlay  •  OK = Senderliste  •  OK (lang) = Schnellmenü  •  ▲/▼ / CH± = Zappen  •  0–9 = Kanalnummer")
        SettingsInfoRow("TV-Guide (EPG)", "◀ = Gruppen / Menü öffnen  •  ▶ = EPG-Sendungen  •  OK = Vollbild starten  •  ● Rot = Favorit")
        SettingsInfoRow("Filme & Serien (VOD)", "Play/Pause = Pause  •  ◀/▶ = ±10 Sek.  •  RW/FF = ±30 Sek.  •  Zurück = Beenden")
        SettingsInfoRow("Fire TV & TV-Tasten", "Menü (≡) = Einstellungen/Schnellmenü  •  Rot = Favorit  •  Grün = Senderliste  •  Gelb = Vorheriger Sender  •  Blau = Bild-in-Bild")
    }
}

@Composable
private fun SettingsInfoRow(title: String, value: String) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        backgroundColor = TiViColors.GlassSurfaceSubtle
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(title, color = TiViColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = TiViColors.TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}
