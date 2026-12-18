package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AlienDefinition
import com.example.data.model.MuseumBackdrop
import com.example.data.model.MuseumPose
import com.example.data.model.OmniArchive10000
import com.example.data.model.PlayerSnapshot
import com.example.data.model.SeriesEra
import com.example.engine3d.MuseumGLSurfaceView
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@Composable
fun MuseumScreen(
    snapshot: PlayerSnapshot,
    selectedIndex: Int?,
    pose: MuseumPose,
    backdrop: MuseumBackdrop,
    onOpenAlien: (Int) -> Unit,
    onCloseAlien: () -> Unit,
    onSetPose: (MuseumPose) -> Unit,
    onSetBackdrop: (MuseumBackdrop) -> Unit,
    onPlayVoice: (AlienDefinition) -> Unit,
    onUnlockAlien: (Int) -> Unit,
    onUnlockBatch: (Int, Int) -> Unit,
    onUnlockMasterControl: () -> Unit,
    onModelRotated: () -> Unit,
    onTestInBattle: (AlienDefinition) -> Unit
) {
    if (selectedIndex != null) {
        MuseumDetailExhibit(
            index1Based = selectedIndex,
            snapshot = snapshot,
            pose = pose,
            backdrop = backdrop,
            onBack = onCloseAlien,
            onSetPose = onSetPose,
            onSetBackdrop = onSetBackdrop,
            onPlayVoice = onPlayVoice,
            onUnlockAlien = onUnlockAlien,
            onModelRotated = onModelRotated,
            onTestInBattle = onTestInBattle
        )
        return
    }

    var query by remember { mutableStateOf("") }
    var eraFilter by remember { mutableStateOf<SeriesEra?>(null) }
    var unlockedOnly by remember { mutableStateOf(false) }
    var pageLimit by remember { mutableIntStateOf(60) }

    val indices = remember(query, eraFilter, unlockedOnly, pageLimit, snapshot.unlockedArchiveCount) {
        OmniArchive10000.search(query, eraFilter, unlockedOnly, { snapshot.isArchiveIndexUnlocked(it) }, limit = pageLimit)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("3D ALIEN MUSEUM", style = MaterialTheme.typography.headlineLarge, color = IceWhite)
                Text("${snapshot.unlockedArchiveCount} / 10,000 Specimens Unlocked", style = MaterialTheme.typography.bodyMedium, color = OmnitrixEmerald)
            }
            Surface(color = SlateCard, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, SolarAmber.copy(0.5f))) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                    Text("${snapshot.coins}", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                }
            }
        }

        // Batch Unlock Strip for unlocking up to all 10,000 aliens!
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = { onUnlockBatch(10, 200) },
                    modifier = Modifier.height(48.dp)
                ) { Text("+10 DNA (200)", color = OmnitrixEmerald) }
            }
            item {
                OutlinedButton(
                    onClick = { onUnlockBatch(100, 650) },
                    modifier = Modifier.height(48.dp)
                ) { Text("+100 DNA (650)", color = CosmicTeal) }
            }
            if (snapshot.unlockedArchiveCount < OmniArchive10000.TOTAL_ALIENS) {
                item {
                    Button(
                        onClick = onUnlockMasterControl,
                        colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                        modifier = Modifier.height(48.dp).testTag("museum_unlock_10k")
                    ) { Text("UNLOCK ALL 10,000") }
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it; pageLimit = 60 },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = MutedSage) },
            placeholder = { Text("Search name or #1–#10000") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("museum_search_input")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                FilterPill("All", eraFilter == null && !unlockedOnly) { eraFilter = null; unlockedOnly = false }
            }
            item {
                FilterPill("Unlocked", unlockedOnly) { unlockedOnly = !unlockedOnly }
            }
            items(SeriesEra.entries) { era ->
                FilterPill(era.shortName, eraFilter == era) { eraFilter = if (eraFilter == era) null else era }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(indices, key = { it }) { idx ->
                val alien = remember(idx) { OmniArchive10000.getByIndex(idx) }
                val unlocked = snapshot.isArchiveIndexUnlocked(idx)
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAlien(idx) }
                        .testTag("museum_alien_$idx")
                        .border(
                            1.dp,
                            if (unlocked) Color(alien.colors.energyHex).copy(alpha = 0.55f) else SlateBorder,
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) Color(alien.colors.primaryHex) else VoidObsidian)
                                    .border(2.dp, if (unlocked) Color(alien.colors.energyHex) else SlateBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (unlocked) {
                                    Text(alien.name.take(2).uppercase(), style = MaterialTheme.typography.labelSmall, color = IceWhite)
                                } else {
                                    Icon(Icons.Default.Lock, null, tint = MutedSage, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("#$idx", style = MaterialTheme.typography.labelSmall, color = MutedSage)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            alien.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) IceWhite else MutedSage,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${alien.era.shortName} • ${alien.role.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) alien.era.accentColor else MutedSage
                        )
                        Text(
                            if (unlocked) "PWR ${alien.powerRating} • Tap for 3D" else "Locked • ${alien.unlockCost} Cores",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) CosmicTeal else SolarAmber
                        )
                    }
                }
            }
            if (indices.size >= pageLimit && query.isBlank()) {
                item {
                    OutlinedButton(
                        onClick = { pageLimit += 60 },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("LOAD MORE", color = OmnitrixEmerald) }
                }
            }
        }
    }
}

@Composable
private fun MuseumDetailExhibit(
    index1Based: Int,
    snapshot: PlayerSnapshot,
    pose: MuseumPose,
    backdrop: MuseumBackdrop,
    onBack: () -> Unit,
    onSetPose: (MuseumPose) -> Unit,
    onSetBackdrop: (MuseumBackdrop) -> Unit,
    onPlayVoice: (AlienDefinition) -> Unit,
    onUnlockAlien: (Int) -> Unit,
    onModelRotated: () -> Unit,
    onTestInBattle: (AlienDefinition) -> Unit
) {
    BackHandler(onBack = onBack)
    val alien = remember(index1Based) { OmniArchive10000.getByIndex(index1Based) }
    val unlocked = snapshot.isArchiveIndexUnlocked(index1Based)

    var manualYaw by remember { mutableFloatStateOf(0f) }
    var autoRotate by remember { mutableStateOf(true) }
    var zoom by remember { mutableFloatStateOf(5.4f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(VoidObsidian),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Interactive 3D OpenGL ES Model Viewer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            autoRotate = false
                            manualYaw -= dragAmount * 0.65f
                            onModelRotated()
                        }
                    }
            ) {
                AndroidView(
                    factory = { ctx -> MuseumGLSurfaceView(ctx) },
                    update = { view -> view.updateExhibit(alien, pose, backdrop, autoRotate, manualYaw, zoom) },
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(VoidObsidian.copy(alpha = 0.65f), CircleShape)
                        .testTag("museum_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = IceWhite)
                }

                // Zoom +/- Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    IconButton(
                        onClick = { zoom = (zoom + 0.6f).coerceAtMost(8.8f) },
                        modifier = Modifier.background(VoidObsidian.copy(alpha = 0.65f), CircleShape)
                    ) { Icon(Icons.Default.Remove, "Zoom out", tint = IceWhite) }
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { zoom = (zoom - 0.6f).coerceAtLeast(3.6f) },
                        modifier = Modifier.background(VoidObsidian.copy(alpha = 0.65f), CircleShape)
                    ) { Icon(Icons.Default.Add, "Zoom in", tint = IceWhite) }
                }

                Surface(
                    color = VoidObsidian.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                ) {
                    Text(
                        "Drag left/right to orbit 3D model • #$index1Based",
                        style = MaterialTheme.typography.labelSmall,
                        color = OmnitrixEmerald,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Pose & Backdrop Controls
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(MuseumPose.entries) { p ->
                    FilterPill(p.label, pose == p) { onSetPose(p) }
                }
                items(MuseumBackdrop.entries) { b ->
                    FilterPill(b.label, backdrop == b) { onSetBackdrop(b) }
                }
            }
        }

        // Dossier Details
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Text("${alien.era.displayName.uppercase()} • ${alien.species}", style = MaterialTheme.typography.labelMedium, color = alien.era.accentColor)
                Text(alien.name, style = MaterialTheme.typography.displayMedium, color = IceWhite)
                Text("Homeworld: ${alien.homeworld} • Role: ${alien.role.label}", style = MaterialTheme.typography.bodyMedium, color = MutedSage)
                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (unlocked) {
                        Button(
                            onClick = { onTestInBattle(alien) },
                            colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(4.dp))
                            Text("BATTLE TEST")
                        }
                    } else {
                        Button(
                            onClick = { onUnlockAlien(index1Based) },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = VoidObsidian),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("UNLOCK (${alien.unlockCost} CORES)") }
                    }
                    OutlinedButton(
                        onClick = { onPlayVoice(alien) },
                        modifier = Modifier.height(48.dp).testTag("museum_voice_button")
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, null, tint = OmnitrixEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("VOICE", color = IceWhite)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Surface(color = SlateCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("COMBAT STATISTICS", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                        StatBar("Strength", alien.strength, Color(0xFFFF6D2E))
                        StatBar("Speed", alien.speed, CosmicTeal)
                        StatBar("Energy", alien.energy, OmnitrixEmerald)
                        StatBar("Defense", alien.defense, SolarAmber)
                        StatBar("Intellect", alien.intellect, Color(0xFFA855F7))
                    }
                }

                Spacer(Modifier.height(12.dp))
                Surface(color = SlateCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("OMNITRIX LORE FILE", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                        Spacer(Modifier.height(6.dp))
                        Text(alien.lore, style = MaterialTheme.typography.bodyLarge, color = IceWhite)
                        Spacer(Modifier.height(8.dp))
                        Text("Known Weakness: ${alien.weaknesses}", style = MaterialTheme.typography.bodyMedium, color = SolarAmber)
                        Spacer(Modifier.height(8.dp))
                        Text("Iconic Quote: \"${alien.voice.transformQuote}\"", style = MaterialTheme.typography.bodyMedium, color = CosmicTeal)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Surface(color = SlateCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("UNLOCKABLE ABILITIES", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                        alien.abilities.forEach { ab ->
                            val lvl = snapshot.abilityLevel(alien.id, ab.slot)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ab.name, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                                    Text(ab.description, style = MaterialTheme.typography.bodyMedium, color = MutedSage)
                                }
                                Text("LV $lvl", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBar(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MutedSage, modifier = Modifier.width(74.dp))
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = VoidObsidian
        )
        Spacer(Modifier.width(8.dp))
        Text("$value", style = MaterialTheme.typography.labelMedium, color = IceWhite, modifier = Modifier.width(28.dp))
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) OmnitrixEmerald else SlateCard,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .border(1.dp, if (selected) OmnitrixEmerald else SlateBorder, RoundedCornerShape(50))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) VoidObsidian else IceWhite)
        }
    }
}
