package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OmniArchive10000
import com.example.data.model.PlayerSnapshot
import com.example.data.model.PlaylistModel
import com.example.data.model.SeriesEra
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    snapshot: PlayerSnapshot,
    playlists: List<PlaylistModel>,
    onSetActive: (Int) -> Unit,
    onUnlockPlaylist: (Int) -> Unit,
    onRenamePlaylist: (Int, String) -> Unit,
    onUpdateSlot: (Int, Int, String) -> Unit,
    onAutoFillEra: (Int, SeriesEra) -> Unit
) {
    var selectedPlaylistId by remember { mutableIntStateOf(snapshot.activePlaylistId.coerceIn(1, 6)) }
    val selected = playlists.firstOrNull { it.id == selectedPlaylistId } ?: playlists.firstOrNull()
    var editingSlotIndex by remember { mutableStateOf<Int?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CUSTOM PLAYLISTS", style = MaterialTheme.typography.headlineLarge, color = IceWhite)
                Text("10 aliens per dial • ${snapshot.unlockedPlaylistCount}/6 playlists unlocked", style = MaterialTheme.typography.bodyMedium, color = MutedSage)
            }
            Surface(color = SlateCard, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, SolarAmber.copy(0.5f))) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                    Text("${snapshot.coins}", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                }
            }
        }

        // Playlist Selector Chips (1..6)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(playlists, key = { it.id }) { pl ->
                val isSel = pl.id == selectedPlaylistId
                val isActive = pl.id == snapshot.activePlaylistId
                Surface(
                    color = when {
                        isSel -> OmnitrixEmerald
                        pl.isUnlocked -> SlateCard
                        else -> SlateCard.copy(alpha = 0.55f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { selectedPlaylistId = pl.id }
                        .testTag("playlist_tab_${pl.id}")
                        .border(1.dp, if (isActive) SolarAmber else SlateBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!pl.isUnlocked) {
                            Icon(Icons.Default.Lock, null, tint = MutedSage, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        } else if (isActive) {
                            Icon(Icons.Default.CheckCircle, null, tint = if (isSel) VoidObsidian else SolarAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            pl.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSel) VoidObsidian else if (pl.isUnlocked) IceWhite else MutedSage
                        )
                    }
                }
            }
        }

        if (selected != null) {
            if (!selected.isUnlocked) {
                // Locked playlist unlock card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(SlateCard)
                            .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp)
                    ) {
                        Icon(Icons.Default.Lock, null, tint = SolarAmber, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("PLAYLIST #${selected.id} LOCKED", style = MaterialTheme.typography.headlineMedium, color = IceWhite)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Unlock this extra 10-alien Omnitrix loadout slot to swap squads instantly before any boss battle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                        Spacer(Modifier.height(16.dp))
                        val isNext = selected.id == snapshot.unlockedPlaylistCount + 1
                        Button(
                            onClick = { onUnlockPlaylist(selected.id) },
                            enabled = isNext,
                            colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                            modifier = Modifier.height(48.dp).testTag("unlock_playlist_button")
                        ) {
                            Text(if (isNext) "UNLOCK FOR ${selected.unlockCost} CORES" else "UNLOCK PREVIOUS SLOT FIRST")
                        }
                    }
                }
            } else {
                // Actions row for selected unlocked playlist
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onSetActive(selected.id) },
                        enabled = selected.id != snapshot.activePlaylistId,
                        colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("set_active_playlist_button")
                    ) {
                        Text(if (selected.id == snapshot.activePlaylistId) "ACTIVE IN BATTLE" else "SET ACTIVE DIAL")
                    }
                    OutlinedButton(
                        onClick = { showRenameDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("rename_playlist_button")
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp), tint = IceWhite)
                        Spacer(Modifier.width(4.dp))
                        Text("RENAME", color = IceWhite)
                    }
                }

                // Quick auto-fill by era
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Text("AUTO-FILL:", style = MaterialTheme.typography.labelSmall, color = MutedSage, modifier = Modifier.padding(top = 12.dp, end = 4.dp))
                    }
                    items(SeriesEra.entries) { era ->
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onAutoFillEra(selected.id, era) }
                                .border(1.dp, era.accentColor.copy(alpha = 0.6f), RoundedCornerShape(50))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(era.shortName, style = MaterialTheme.typography.labelMedium, color = era.accentColor)
                            }
                        }
                    }
                }

                // 10 Alien Slots Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(selected.alienIds) { index, alienId ->
                        val alien = remember(alienId) { OmniArchive10000.getById(alienId) }
                        val archiveNum = remember(alienId) { OmniArchive10000.indexForAlienId(alienId) }
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingSlotIndex = index }
                                .testTag("playlist_slot_$index")
                                .border(1.dp, Color(alien.colors.energyHex).copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(alien.colors.primaryHex))
                                        .border(2.dp, Color(alien.colors.energyHex), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        alien.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IceWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text("#$archiveNum • ${alien.role.label}", style = MaterialTheme.typography.labelSmall, color = CosmicTeal)
                                    Text("PWR ${alien.powerRating}", style = MaterialTheme.typography.labelSmall, color = MutedSage)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename Playlist Dialog
    if (showRenameDialog && selected != null) {
        var draft by remember(selected.name) { mutableStateOf(selected.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = SlateCard,
            title = { Text("Rename Playlist", color = IceWhite) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    label = { Text("Playlist Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenamePlaylist(selected.id, draft)
                    showRenameDialog = false
                }) { Text("SAVE", color = OmnitrixEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("CANCEL", color = MutedSage) }
            }
        )
    }

    // 10,000-Alien Picker Bottom Sheet
    val slotIdx = editingSlotIndex
    if (slotIdx != null && selected != null) {
        var query by remember { mutableStateOf("") }
        var eraFilter by remember { mutableStateOf<SeriesEra?>(null) }
        val matches = remember(query, eraFilter, snapshot.unlockedArchiveCount) {
            OmniArchive10000.search(query, eraFilter, unlockedOnly = true, isUnlocked = { snapshot.isArchiveIndexUnlocked(it) }, limit = 60)
        }
        ModalBottomSheet(
            onDismissRequest = { editingSlotIndex = null },
            containerColor = VoidObsidian
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(480.dp)) {
                Text("Select Alien for Slot #${slotIdx + 1}", style = MaterialTheme.typography.headlineMedium, color = IceWhite)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    placeholder = { Text("Search name or #ID (1-10000)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Surface(
                            color = if (eraFilter == null) OmnitrixEmerald else SlateCard,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp).clickable { eraFilter = null }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("All", color = if (eraFilter == null) VoidObsidian else IceWhite)
                            }
                        }
                    }
                    items(SeriesEra.entries) { era ->
                        Surface(
                            color = if (eraFilter == era) era.accentColor else SlateCard,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp).clickable { eraFilter = era }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(era.shortName, color = if (eraFilter == era) VoidObsidian else IceWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(matches, key = { it }) { idx ->
                        val a = remember(idx) { OmniArchive10000.getByIndex(idx) }
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                onUpdateSlot(selected.id, slotIdx, a.id)
                                editingSlotIndex = null
                            }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(34.dp).clip(CircleShape)
                                        .background(Color(a.colors.primaryHex))
                                        .border(1.5.dp, Color(a.colors.energyHex), CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${a.name} (#$idx)", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                                    Text("${a.species} • ${a.role.label} • PWR ${a.powerRating}", style = MaterialTheme.typography.labelSmall, color = MutedSage)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
