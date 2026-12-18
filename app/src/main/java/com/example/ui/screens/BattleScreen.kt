package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AlienDefinition
import com.example.data.model.StoryCatalog
import com.example.data.model.StoryMission
import com.example.engine3d.BattleGLSurfaceView
import com.example.engine3d.BattleHudSnapshot
import com.example.engine3d.BattleSceneController
import com.example.ui.theme.BossCrimson
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoidObsidian
import com.example.viewmodel.MissionRewardSummary
import com.example.viewmodel.VoiceCaption
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BattleScreen(
    controller: BattleSceneController,
    playlistAliens: List<AlienDefinition>,
    touchScale: Float,
    caption: VoiceCaption?,
    reward: MissionRewardSummary?,
    onExit: () -> Unit,
    onNextMission: (StoryMission) -> Unit,
    onRetry: (StoryMission) -> Unit
) {
    BackHandler {
        if (reward != null) onExit() else controller.paused = !controller.paused
    }
    val haptics = LocalHapticFeedback.current
    var hud by remember(controller) { mutableStateOf(controller.hudSnapshot) }
    var dialOpen by remember { mutableStateOf(false) }

    // Poll simulation snapshot at ~30Hz for crisp Compose HUD without flooding recompositions
    LaunchedEffect(controller) {
        while (true) {
            hud = controller.hudSnapshot
            delay(33L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        // Fullscreen 3D OpenGL ES Combat Viewport with Touch-Drag Camera Orbit
        AndroidView(
            factory = { ctx -> BattleGLSurfaceView(ctx, controller) },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(controller) {
                    detectDragGestures { _, dragAmount ->
                        controller.orbitCamera(dragAmount.x, dragAmount.y)
                    }
                }
        )

        // Floating Damage Numbers
        hud.damages.forEach { d ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = d.text,
                    style = if (d.isCrit) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                    color = when {
                        d.isHeal -> OmnitrixEmerald
                        d.isCrit -> SolarAmber
                        d.text.startsWith("-") -> BossCrimson
                        else -> IceWhite
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = (d.screenX * 290).dp,
                            y = (d.screenY * 520).dp
                        )
                )
            }
        }

        // Top Safe-Area Combat HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hero Status Bars
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VoidObsidian.copy(alpha = 0.72f))
                        .border(1.dp, Color(hud.activeAlien.colors.energyHex).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            hud.activeAlien.name.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = OmnitrixEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${hud.playerHp}/${hud.playerMaxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceWhite
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (hud.playerHp.toFloat() / hud.playerMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(3.dp)),
                        color = OmnitrixEmerald,
                        trackColor = SlateCard
                    )
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { (hud.energy / hud.maxEnergy.coerceAtLeast(1f)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = CosmicTeal,
                        trackColor = SlateCard
                    )
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { (hud.ultimateCharge / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = if (hud.ultimateCharge >= 100f) SolarAmber else Color(0xFFA855F7),
                        trackColor = SlateCard
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            if (hud.bossActive) "BOSS!" else "W${hud.currentWave}/${hud.totalWaves}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hud.bossActive) BossCrimson else SolarAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (hud.combo > 1) {
                        Text(
                            "${hud.combo}x COMBO",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = { controller.paused = !controller.paused },
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .background(VoidObsidian.copy(alpha = 0.72f), CircleShape)
                        .testTag("battle_pause_button")
                ) {
                    Icon(if (hud.paused) Icons.Default.PlayArrow else Icons.Default.Pause, "Pause", tint = IceWhite)
                }
            }

            // Boss Health Bar
            if (hud.bossActive) {
                Spacer(Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(VoidObsidian.copy(alpha = 0.80f))
                        .border(1.dp, BossCrimson.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("BOSS: ${hud.bossName.uppercase()}", style = MaterialTheme.typography.labelMedium, color = BossCrimson)
                        Text("${hud.bossHp}/${hud.bossMaxHp}", style = MaterialTheme.typography.labelSmall, color = IceWhite)
                    }
                    LinearProgressIndicator(
                        progress = { (hud.bossHp.toFloat() / hud.bossMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = BossCrimson,
                        trackColor = SlateCard
                    )
                }
            }

            // Crossover AI Allies Squad Indicator
            if (hud.allyNames.isNotEmpty()) {
                Surface(
                    color = VoidObsidian.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .border(1.dp, CosmicTeal.copy(alpha = 0.75f), RoundedCornerShape(50))
                ) {
                    Text(
                        "ALLIES ACTIVE: ${hud.allyNames.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CosmicTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Live Synthesized Voice Caption Banner
            AnimatedVisibility(visible = caption != null, enter = fadeIn(), exit = fadeOut()) {
                caption?.let { c ->
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .border(1.dp, OmnitrixEmerald.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            "${c.speaker}: \"${c.text}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Mobile Touch Controls Layer (Left Virtual Analog Stick + Right Action Arc)
        if (!hud.paused && reward == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Left Virtual Joystick
                VirtualThumbstick(
                    sizeDp = (128f * touchScale).dp,
                    modifier = Modifier.align(Alignment.BottomStart),
                    onMove = { x, y -> controller.setJoystick(x, y) }
                )

                // Right Tactile Action Cluster
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        // Omnitrix 10-Alien Dial Button
                        Surface(
                            color = OmnitrixEmerald,
                            shape = CircleShape,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size((58f * touchScale).dp)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dialOpen = !dialOpen
                                }
                                .testTag("omnitrix_dial_button")
                                .border(2.dp, IceWhite, CircleShape)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.SwapHoriz, "Transform", tint = VoidObsidian, modifier = Modifier.size(22.dp))
                                Text("DIAL", style = MaterialTheme.typography.labelSmall, color = VoidObsidian)
                            }
                        }

                        // Ultimate Burst Button
                        val ultReady = hud.ultimateCharge >= 100f
                        Surface(
                            color = if (ultReady) SolarAmber else SlateCard.copy(alpha = 0.78f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size((58f * touchScale).dp)
                                .clickable(enabled = ultReady) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    controller.triggerUltimate()
                                }
                                .testTag("ultimate_button")
                                .border(2.dp, if (ultReady) IceWhite else SolarAmber.copy(0.45f), CircleShape)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.Whatshot, "Ultimate", tint = if (ultReady) VoidObsidian else SolarAmber, modifier = Modifier.size(22.dp))
                                Text(if (ultReady) "ULT!" else "${hud.ultimateCharge.toInt()}%", style = MaterialTheme.typography.labelSmall, color = if (ultReady) VoidObsidian else IceWhite)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                        // Dodge Button
                        ActionPadButton(
                            label = "DODGE",
                            color = CosmicTeal,
                            cooldownRatio = hud.dodgeCooldownRatio,
                            sizeDp = (58f * touchScale).dp,
                            tag = "dodge_button"
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            controller.triggerDodge()
                        }

                        // Special Attack Button
                        ActionPadButton(
                            label = "POWER",
                            color = Color(hud.activeAlien.colors.energyHex),
                            cooldownRatio = hud.specialCooldownRatio,
                            sizeDp = (64f * touchScale).dp,
                            tag = "special_button"
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            controller.triggerSpecial()
                        }

                        // Primary Strike Button
                        ActionPadButton(
                            label = "STRIKE",
                            color = OmnitrixEmerald,
                            cooldownRatio = 0f,
                            sizeDp = (76f * touchScale).dp,
                            tag = "strike_button"
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            controller.triggerStrike()
                        }
                    }
                }
            }
        }

        // Radial 10-Alien Omnitrix Transformation Wheel Overlay
        AnimatedVisibility(visible = dialOpen, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidObsidian.copy(alpha = 0.72f))
                    .clickable { dialOpen = false },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(310.dp), contentAlignment = Alignment.Center) {
                    // Glowing Ring Guide
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(OmnitrixEmerald.copy(alpha = 0.35f), style = Stroke(width = 4.dp.toPx()))
                    }
                    // Center Close Core
                    Surface(
                        color = OmnitrixEmerald,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(66.dp)
                            .clickable { dialOpen = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, "Close Dial", tint = VoidObsidian)
                        }
                    }

                    // 10 Alien Radial Slots from active playlist!
                    val rPx = with(LocalDensity.current) { 118.dp.toPx() }
                    playlistAliens.take(10).forEachIndexed { idx, alien ->
                        val angle = (idx * 36.0 - 90.0) * PI / 180.0
                        val ox = (cos(angle) * rPx).roundToInt()
                        val oy = (sin(angle) * rPx).roundToInt()
                        Surface(
                            color = if (alien.id == hud.activeAlien.id) OmnitrixEmerald else SlateCard,
                            shape = CircleShape,
                            modifier = Modifier
                                .offset { IntOffset(ox, oy) }
                                .size(58.dp)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    controller.transformTo(alien)
                                    dialOpen = false
                                }
                                .testTag("dial_slot_$idx")
                                .border(2.dp, Color(alien.colors.energyHex), CircleShape)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Text(
                                    alien.name.take(5).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (alien.id == hud.activeAlien.id) VoidObsidian else IceWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pause Overlay
        if (hud.paused && reward == null) {
            Box(
                modifier = Modifier.fillMaxSize().background(VoidObsidian.copy(alpha = 0.78f)),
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
                    Text("PAUSED", style = MaterialTheme.typography.headlineLarge, color = OmnitrixEmerald)
                    Spacer(Modifier.height(6.dp))
                    Text("CH ${controller.mission.chapter}: ${controller.mission.title}", style = MaterialTheme.typography.bodyMedium, color = MutedSage)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { controller.paused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                        modifier = Modifier.width(200.dp).height(48.dp)
                    ) { Text("RESUME") }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.width(200.dp).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = IceWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("EXIT TO STORY", color = IceWhite)
                    }
                }
            }
        }

        // Victory / Defeat Summary Modal
        if (reward != null) {
            Box(
                modifier = Modifier.fillMaxSize().background(VoidObsidian.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(SlateCard)
                        .border(2.dp, if (reward.victory) OmnitrixEmerald else BossCrimson, RoundedCornerShape(22.dp))
                        .padding(22.dp)
                ) {
                    Text(
                        if (reward.victory) "BOSS DEFEATED!" else "DEFEATED",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (reward.victory) OmnitrixEmerald else BossCrimson
                    )
                    Text(reward.mission.title, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                    Spacer(Modifier.height(10.dp))
                    if (reward.victory) {
                        Row {
                            repeat(3) { i ->
                                Icon(
                                    Icons.Default.Star, null,
                                    tint = if (i < reward.stars) SolarAmber else SlateBorder,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                            Text("+${reward.coinsEarned}", style = MaterialTheme.typography.titleMedium, color = SolarAmber)
                        }
                        Text("+${reward.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = OmnitrixEmerald)
                        Text("${reward.maxCombo}x MAX", style = MaterialTheme.typography.titleMedium, color = CosmicTeal)
                    }
                    if (reward.unlockedAlienName != null) {
                        Spacer(Modifier.height(10.dp))
                        Text("DNA UNLOCKED: ${reward.unlockedAlienName} + New Pod!", style = MaterialTheme.typography.labelLarge, color = OmnitrixEmerald)
                    }
                    if (reward.unlockedPlaylistSlot != null) {
                        Text("PLAYLIST SLOT #${reward.unlockedPlaylistSlot} UNLOCKED!", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                    }
                    Spacer(Modifier.height(18.dp))
                    val nextMission = StoryCatalog.MISSIONS.firstOrNull { it.chapter == reward.mission.chapter + 1 }
                    if (reward.victory && nextMission != null) {
                        Button(
                            onClick = { onNextMission(nextMission) },
                            colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("NEXT LEVEL: CH ${nextMission.chapter}") }
                        Spacer(Modifier.height(8.dp))
                    } else {
                        Button(
                            onClick = { onRetry(reward.mission) },
                            colors = ButtonDefaults.buttonColors(containerColor = OmnitrixEmerald, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("RETRY MISSION") }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("RETURN TO MENU", color = IceWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualThumbstick(
    sizeDp: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    val maxPx = with(LocalDensity.current) { (sizeDp * 0.34f).toPx() }

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(VoidObsidian.copy(alpha = 0.42f))
            .border(2.dp, OmnitrixEmerald.copy(alpha = 0.55f), CircleShape)
            .pointerInput(maxPx) {
                detectDragGestures(
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    }
                ) { change, drag ->
                    change.consume()
                    val next = knob + drag
                    val dist = hypot(next.x, next.y)
                    val clamped = if (dist > maxPx) Offset(next.x / dist * maxPx, next.y / dist * maxPx) else next
                    knob = clamped
                    onMove(clamped.x / maxPx, clamped.y / maxPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                .size(sizeDp * 0.42f)
                .clip(CircleShape)
                .background(OmnitrixEmerald.copy(alpha = 0.85f))
                .border(2.dp, IceWhite, CircleShape)
        )
    }
}

@Composable
private fun ActionPadButton(
    label: String,
    color: Color,
    cooldownRatio: Float,
    sizeDp: androidx.compose.ui.unit.Dp,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (cooldownRatio > 0f) SlateCard.copy(alpha = 0.72f) else color.copy(alpha = 0.90f),
        shape = CircleShape,
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(sizeDp)
            .clickable(enabled = cooldownRatio <= 0f, onClick = onClick)
            .testTag(tag)
            .border(2.dp, if (cooldownRatio > 0f) SlateBorder else IceWhite, CircleShape)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                if (cooldownRatio > 0f) "${(cooldownRatio * 10).toInt()}" else label,
                style = MaterialTheme.typography.labelLarge,
                color = if (cooldownRatio > 0f) MutedSage else VoidObsidian,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
