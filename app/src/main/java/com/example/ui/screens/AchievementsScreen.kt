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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AchievementCatalog
import com.example.data.model.AchievementCategory
import com.example.data.model.PlayerSnapshot
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@Composable
fun AchievementsScreen(
    snapshot: PlayerSnapshot,
    onClaim: (String) -> Unit,
    onClaimAll: () -> Unit
) {
    var selectedCat by remember { mutableStateOf<AchievementCategory?>(null) }
    val all = AchievementCatalog.ALL
    val readyCount = remember(snapshot) {
        all.count { it.id !in snapshot.claimedAchievementIds && snapshot.achievementProgress(it) >= it.target }
    }
    val filtered = remember(selectedCat, snapshot) {
        all.filter { selectedCat == null || it.category == selectedCat }
            .sortedByDescending { def ->
                when {
                    def.id !in snapshot.claimedAchievementIds && snapshot.achievementProgress(def) >= def.target -> 2
                    def.id !in snapshot.claimedAchievementIds -> 1
                    else -> 0
                }
            }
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
                Text("ACHIEVEMENTS", style = MaterialTheme.typography.headlineLarge, color = IceWhite)
                Text("${snapshot.claimedAchievementIds.size} / ${all.size} Claimed", style = MaterialTheme.typography.bodyMedium, color = SolarAmber)
            }
            if (readyCount > 0) {
                Button(
                    onClick = onClaimAll,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = VoidObsidian),
                    modifier = Modifier.height(48.dp).testTag("claim_all_button")
                ) { Text("CLAIM ALL ($readyCount)") }
            }
        }

        LinearProgressIndicator(
            progress = { snapshot.claimedAchievementIds.size.toFloat() / all.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = SolarAmber,
            trackColor = SlateCard
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                AchPill("All (${all.size})", selectedCat == null) { selectedCat = null }
            }
            items(AchievementCategory.entries) { cat ->
                AchPill(cat.label, selectedCat == cat) { selectedCat = cat }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp, top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { def ->
                val prog = snapshot.achievementProgress(def)
                val claimed = def.id in snapshot.claimedAchievementIds
                val ready = !claimed && prog >= def.target
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (ready) SolarAmber else def.rarity.color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (claimed) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                            null,
                            tint = if (claimed) OmnitrixEmerald else def.rarity.color,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(def.title, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                                Spacer(Modifier.width(6.dp))
                                Text(def.rarity.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = def.rarity.color)
                            }
                            Text(def.description, style = MaterialTheme.typography.bodyMedium, color = MutedSage)
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (prog.toFloat() / def.target).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = if (claimed) OmnitrixEmerald else def.rarity.color,
                                trackColor = VoidObsidian
                            )
                            Text("$prog / ${def.target}", style = MaterialTheme.typography.labelSmall, color = MutedSage)
                        }
                        Spacer(Modifier.width(8.dp))
                        when {
                            claimed -> Text("DONE", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                            ready -> Button(
                                onClick = { onClaim(def.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = VoidObsidian),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Bolt, null, modifier = Modifier.size(14.dp))
                                Text("${def.coinReward}")
                            }
                            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bolt, null, tint = MutedSage, modifier = Modifier.size(14.dp))
                                Text("${def.coinReward}", style = MaterialTheme.typography.labelMedium, color = MutedSage)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) SolarAmber else SlateCard,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .border(1.dp, if (selected) SolarAmber else SlateBorder, RoundedCornerShape(50))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) VoidObsidian else IceWhite)
        }
    }
}
