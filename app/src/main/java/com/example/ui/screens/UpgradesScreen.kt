package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AlienDefinition
import com.example.data.model.PlayerSnapshot
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian

@Composable
fun UpgradesScreen(
    snapshot: PlayerSnapshot,
    activeAliens: List<AlienDefinition>,
    onBack: () -> Unit,
    onUpgradeGlobal: (Int) -> Unit,
    onUpgradeAbility: (String, Int, Int) -> Unit,
    onTouchScaleChange: (Float) -> Unit
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(VoidObsidian),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("upgrades_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = IceWhite)
                    }
                    Text("OMNITRIX LAB", style = MaterialTheme.typography.headlineLarge, color = IceWhite)
                }
                Surface(color = SlateCard, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, SolarAmber.copy(0.5f))) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                        Text("${snapshot.coins}", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                    }
                }
            }
        }

        // Mobile Touch Controls Size Calibration
        item {
            Surface(color = SlateCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("MOBILE TOUCH CONTROLS SCALE", style = MaterialTheme.typography.labelLarge, color = CosmicTeal)
                    Text("Adjust thumbstick & action button size (${(snapshot.touchScale * 100).toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = MutedSage)
                    Slider(
                        value = snapshot.touchScale,
                        onValueChange = onTouchScaleChange,
                        valueRange = 0.8f..1.35f
                    )
                }
            }
        }

        // Global Omnitrix Hardware Upgrades
        item {
            Text("OMNITRIX CORE UPGRADES", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
            Spacer(Modifier.height(6.dp))
            val globals = listOf(
                Triple(0, "Max Energy Capacity", snapshot.globalEnergyLevel),
                Triple(1, "Recharge Efficiency", snapshot.globalRechargeLevel),
                Triple(2, "Transform Shockwave", snapshot.globalShockwaveLevel)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                globals.forEach { (idx, name, level) ->
                    val cost = 150 + (level - 1) * 120
                    Surface(color = SlateCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(14.dp))) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                                Text("Level $level / 10", style = MaterialTheme.typography.labelSmall, color = OmnitrixEmerald)
                            }
                            Button(
                                onClick = { onUpgradeGlobal(idx) },
                                enabled = level < 10,
                                colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                                modifier = Modifier.height(48.dp)
                            ) { Text(if (level >= 10) "MAX" else "$cost") }
                        }
                    }
                }
            }
        }

        // Active Playlist Alien Ability Upgrades
        item {
            Spacer(Modifier.height(4.dp))
            Text("ACTIVE ALIEN ABILITIES", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
        }
        items(activeAliens, key = { it.id }) { alien ->
            Surface(color = SlateCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${alien.name} • ${alien.role.label}", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                    alien.abilities.forEach { ab ->
                        val lvl = snapshot.abilityLevel(alien.id, ab.slot)
                        val cost = ab.unlockCost + lvl * 60
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ab.name} (Lv $lvl/${ab.maxLevel})", style = MaterialTheme.typography.bodyMedium, color = IceWhite)
                                Text(ab.description, style = MaterialTheme.typography.labelSmall, color = MutedSage)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onUpgradeAbility(alien.id, ab.slot, cost) },
                                enabled = lvl < ab.maxLevel,
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicTeal, contentColor = VoidObsidian),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (lvl >= ab.maxLevel) "MAX" else "$cost")
                            }
                        }
                    }
                }
            }
        }
    }
}
