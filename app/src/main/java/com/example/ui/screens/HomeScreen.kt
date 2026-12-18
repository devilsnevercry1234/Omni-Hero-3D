package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.VoiceOverOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AchievementCatalog
import com.example.data.model.AlienDefinition
import com.example.data.model.AppScreen
import com.example.data.model.OmniArchive10000
import com.example.data.model.PlayerSnapshot
import com.example.data.model.StoryCatalog
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@Composable
fun HomeScreen(
    snapshot: PlayerSnapshot,
    activeAliens: List<AlienDefinition>,
    onQuickBattle: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onToggleSound: () -> Unit,
    onToggleVoice: () -> Unit,
    onUnlockMasterControl: () -> Unit
) {
    val cleared = snapshot.missionStars.count { it.value > 0 }
    val readyAchievements = AchievementCatalog.ALL.count {
        it.id !in snapshot.claimedAchievementIds && snapshot.achievementProgress(it) >= it.target
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_omnitrix),
                    contentDescription = "Omni Hero 3D Key Art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    VoidObsidian.copy(alpha = 0.25f),
                                    VoidObsidian.copy(alpha = 0.65f),
                                    VoidObsidian
                                )
                            )
                        )
                )

                // Top status strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OmnitrixEmerald.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${snapshot.coins} CORES",
                                style = MaterialTheme.typography.labelLarge,
                                color = SolarAmber
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier
                                .testTag("toggle_voice_button")
                                .background(VoidObsidian.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Icon(
                                if (snapshot.voiceEnabled) Icons.Default.RecordVoiceOver else Icons.Default.VoiceOverOff,
                                contentDescription = "Toggle voice acting",
                                tint = if (snapshot.voiceEnabled) OmnitrixEmerald else MutedSage
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .testTag("toggle_sound_button")
                                .background(VoidObsidian.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Icon(
                                if (snapshot.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Toggle sound effects",
                                tint = if (snapshot.soundEnabled) OmnitrixEmerald else MutedSage
                            )
                        }
                    }
                }

                // Title & Hero Time CTA
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        "OMNITRIX ARCHIVE • 10,000 ALIENS",
                        style = MaterialTheme.typography.labelMedium,
                        color = OmnitrixEmerald
                    )
                    Text(
                        "OMNI HERO 3D",
                        style = MaterialTheme.typography.displayMedium,
                        color = IceWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "120 Boss Levels • Classic to Omniverse • 3D Museum",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = onQuickBattle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OmnitrixEmerald,
                                contentColor = VoidObsidian
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .testTag("play_now_button")
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text("IT'S HERO TIME!", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = SlateCard.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onNavigate(AppScreen.UPGRADES) }
                                .testTag("home_upgrades_chip")
                                .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Upgrade, null, tint = CosmicTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("LAB", style = MaterialTheme.typography.labelLarge, color = IceWhite)
                            }
                        }
                    }
                }
            }
        }

        // Rank & Progress Stats Row
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SlateCard)
                    .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("RANK ${snapshot.omnitrixRank}", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                        Text(snapshot.rankTitle, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                    }
                    Text(
                        "${snapshot.xp % 250} / 250 XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSage
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { snapshot.rankProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = OmnitrixEmerald,
                    trackColor = VoidObsidian
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatBadge("ALIENS", "${snapshot.unlockedArchiveCount}/${OmniArchive10000.TOTAL_ALIENS}", OmnitrixEmerald)
                    StatBadge("LEVELS", "$cleared/${StoryCatalog.MISSIONS.size}", CosmicTeal)
                    StatBadge("TROPHIES", "${snapshot.claimedAchievementIds.size}/200", SolarAmber)
                }
            }
        }

        // Active 10-Alien Playlist Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ACTIVE 10-ALIEN PLAYLIST", style = MaterialTheme.typography.labelLarge, color = IceWhite)
                Text(
                    "Edit →",
                    style = MaterialTheme.typography.labelMedium,
                    color = OmnitrixEmerald,
                    modifier = Modifier
                        .clickable { onNavigate(AppScreen.PLAYLISTS) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeAliens, key = { it.id }) { alien ->
                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .width(96.dp)
                            .clickable { onNavigate(AppScreen.MUSEUM) }
                            .border(1.dp, Color(alien.colors.energyHex).copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(alien.colors.primaryHex))
                                    .border(2.dp, Color(alien.colors.energyHex), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    alien.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceWhite
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                alien.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "PWR ${alien.powerRating}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage
                            )
                        }
                    }
                }
            }
        }

        // Quick Hub Navigation Cards
        item {
            Spacer(Modifier.height(14.dp))
            Text(
                "OMNITRIX COMMAND HUB",
                style = MaterialTheme.typography.labelLarge,
                color = IceWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubCard(
                        "Story Mode", "120 Boss Levels",
                        Icons.Default.Shield, OmnitrixEmerald,
                        Modifier.weight(1f).testTag("hub_story_card")
                    ) { onNavigate(AppScreen.STORY) }
                    HubCard(
                        "Playlists", "${snapshot.unlockedPlaylistCount}/6 Custom Slots",
                        Icons.Default.GridView, CosmicTeal,
                        Modifier.weight(1f).testTag("hub_playlists_card")
                    ) { onNavigate(AppScreen.PLAYLISTS) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubCard(
                        "3D Museum", "10,000 Alien Models",
                        Icons.Default.Museum, Color(0xFFA855F7),
                        Modifier.weight(1f).testTag("hub_museum_card")
                    ) { onNavigate(AppScreen.MUSEUM) }
                    HubCard(
                        "Achievements", if (readyAchievements > 0) "$readyAchievements Ready!" else "200 Trophies",
                        Icons.Default.EmojiEvents, SolarAmber,
                        Modifier.weight(1f).testTag("hub_achievements_card")
                    ) { onNavigate(AppScreen.ACHIEVEMENTS) }
                }
            }
        }

        // TV-Special Crossover Banner Card
        item {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .clickable { onNavigate(AppScreen.STORY) }
                    .testTag("home_crossovers_card")
                    .border(1.dp, CosmicTeal.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SPECIAL CROSSOVER EVENTS (6)", style = MaterialTheme.typography.titleMedium, color = CosmicTeal)
                        Text(
                            "Team up in 3D with Generator Rex, Ben 23, Gwen 10, Ben 10,000 & Zak Saturday!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(color = CosmicTeal, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "PLAY",
                            style = MaterialTheme.typography.labelLarge,
                            color = VoidObsidian,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Ben 10,000 Master Control Toggle Card
        if (snapshot.unlockedArchiveCount < OmniArchive10000.TOTAL_ALIENS) {
            item {
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth()
                        .clickable { onUnlockMasterControl() }
                        .testTag("master_control_button")
                        .border(1.dp, OmnitrixEmerald.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BEN 10,000 MASTER CONTROL", style = MaterialTheme.typography.titleMedium, color = OmnitrixEmerald)
                            Text(
                                "Unlock all 10,000 aliens & all 6 custom playlists immediately.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(color = OmnitrixEmerald, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                "UNLOCK",
                                style = MaterialTheme.typography.labelLarge,
                                color = VoidObsidian,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSage)
    }
}

@Composable
private fun HubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(26.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = IceWhite, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedSage, maxLines = 1)
            }
        }
    }
}
