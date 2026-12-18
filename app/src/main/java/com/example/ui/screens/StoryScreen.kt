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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlayerSnapshot
import com.example.data.model.SeriesEra
import com.example.data.model.StoryCatalog
import com.example.data.model.StoryMission
import com.example.ui.theme.BossCrimson
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@Composable
fun StoryScreen(
    snapshot: PlayerSnapshot,
    onLaunchMission: (StoryMission) -> Unit,
    onUnlockEra: (SeriesEra) -> Unit
) {
    var selectedEra by remember { mutableStateOf(SeriesEra.CLASSIC) }
    var showCrossovers by remember { mutableStateOf(false) }
    val missions = remember(selectedEra, showCrossovers) {
        if (showCrossovers) StoryCatalog.CROSSOVERS else StoryCatalog.getByEra(selectedEra)
    }
    val bannerRes = when {
        showCrossovers -> R.drawable.img_hero_omnitrix
        selectedEra == SeriesEra.CLASSIC -> R.drawable.img_era_classic
        selectedEra == SeriesEra.ALIEN_FORCE -> R.drawable.img_era_alienforce
        selectedEra == SeriesEra.ULTIMATE_ALIEN -> R.drawable.img_hero_omnitrix
        else -> R.drawable.img_era_omniverse
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        // Era Selector Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = if (showCrossovers) "TV-Special Crossovers" else selectedEra.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(VoidObsidian.copy(alpha = 0.25f), VoidObsidian.copy(alpha = 0.92f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    if (showCrossovers) "SPECIAL TV CROSSOVER EVENTS" else "STORY CAMPAIGN • 120 BOSS LEVELS",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (showCrossovers) com.example.ui.theme.CosmicTeal else selectedEra.accentColor
                )
                Text(
                    if (showCrossovers) "Multiverse Crossovers" else selectedEra.displayName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = IceWhite
                )
                val eraCleared = missions.count { (snapshot.missionStars[it.id] ?: 0) > 0 }
                Text(
                    if (showCrossovers) "$eraCleared / ${missions.size} Specials Cleared • AI Allies Join You!"
                    else "$eraCleared / ${missions.size} Bosses Defeated",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSage
                )
            }
        }

        // Era + Crossovers Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Surface(
                    color = if (showCrossovers) com.example.ui.theme.CosmicTeal else SlateCard,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { showCrossovers = true }
                        .testTag("era_tab_crossovers")
                        .border(1.dp, com.example.ui.theme.CosmicTeal, RoundedCornerShape(50))
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            "Crossovers (6)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (showCrossovers) VoidObsidian else com.example.ui.theme.CosmicTeal
                        )
                    }
                }
            }
            items(SeriesEra.entries) { era ->
                val isSelected = !showCrossovers && era == selectedEra
                Surface(
                    color = if (isSelected) era.accentColor else SlateCard,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { showCrossovers = false; selectedEra = era }
                        .testTag("era_tab_${era.name.lowercase()}")
                        .border(1.dp, if (isSelected) era.accentColor else SlateBorder, RoundedCornerShape(50))
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text(
                            "${era.shortName} (30)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) VoidObsidian else IceWhite
                        )
                    }
                }
            }
        }

        // Missions List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(missions, key = { it.id }) { mission ->
                val stars = snapshot.missionStars[mission.id] ?: 0
                val isHighlight = mission.isCrossover || mission.stageInEra == 30
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            when {
                                mission.isCrossover -> com.example.ui.theme.CosmicTeal.copy(alpha = 0.78f)
                                mission.stageInEra == 30 -> BossCrimson.copy(alpha = 0.7f)
                                else -> SlateBorder
                            },
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when {
                                        mission.isCrossover -> com.example.ui.theme.CosmicTeal.copy(alpha = 0.22f)
                                        mission.stageInEra == 30 -> BossCrimson.copy(alpha = 0.25f)
                                        else -> selectedEra.accentColor.copy(alpha = 0.2f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        mission.crossoverTag ?: "CH ${mission.chapter}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            mission.isCrossover -> com.example.ui.theme.CosmicTeal
                                            mission.stageInEra == 30 -> BossCrimson
                                            else -> selectedEra.accentColor
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Warning, null, tint = BossCrimson, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    "BOSS: ${mission.bossName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BossCrimson,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(mission.title, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                            Text(
                                if (mission.isCrossover) "Allies: ${mission.allies.joinToString(", ") { it.name }}"
                                else "${mission.biome.displayName} • ${mission.waveCount} wave${if (mission.waveCount > 1) "s" else ""} + Boss",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (mission.isCrossover) com.example.ui.theme.CosmicTeal else MutedSage
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(3) { idx ->
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (idx < stars) SolarAmber else SlateBorder,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(14.dp))
                                Text("+${mission.coinReward}", style = MaterialTheme.typography.labelMedium, color = SolarAmber)
                                Spacer(Modifier.width(8.dp))
                                Text("+${mission.xpReward} XP", style = MaterialTheme.typography.labelMedium, color = OmnitrixEmerald)
                            }
                        }

                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onLaunchMission(mission) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    mission.isCrossover -> com.example.ui.theme.CosmicTeal
                                    isHighlight -> BossCrimson
                                    else -> OmnitrixEmerald
                                },
                                contentColor = VoidObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("play_mission_${mission.id}")
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("PLAY", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
