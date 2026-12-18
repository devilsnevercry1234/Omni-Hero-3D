package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppScreen
import com.example.data.model.StoryCatalog
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MuseumScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.StoryScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OmnitrixEmerald
import com.example.ui.theme.VoidObsidian
import com.example.viewmodel.OmniHeroViewModel

@Composable
fun AppRoot(viewModel: OmniHeroViewModel) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()
    val caption by viewModel.voiceCaption.collectAsStateWithLifecycle()
    val battleCtrl by viewModel.activeBattle.collectAsStateWithLifecycle()
    val battleReward by viewModel.battleReward.collectAsStateWithLifecycle()
    val museumIdx by viewModel.selectedMuseumIndex.collectAsStateWithLifecycle()
    val museumPose by viewModel.museumPose.collectAsStateWithLifecycle()
    val museumBackdrop by viewModel.museumBackdrop.collectAsStateWithLifecycle()

    val activeAliens = viewModel.activePlaylistAliens()

    if (screen == AppScreen.BATTLE && battleCtrl != null) {
        BattleScreen(
            controller = battleCtrl!!,
            playlistAliens = activeAliens,
            touchScale = snapshot.touchScale,
            caption = caption,
            reward = battleReward,
            onExit = { viewModel.exitBattle() },
            onNextMission = { viewModel.startMission(it) },
            onRetry = { viewModel.startMission(it) }
        )
        return
    }

    if (screen != AppScreen.HOME && museumIdx == null) {
        BackHandler { viewModel.navigate(AppScreen.HOME) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = VoidObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = CarbonSurface,
                windowInsets = WindowInsets.navigationBars
            ) {
                val navItems = listOf(
                    Triple(AppScreen.HOME, "Home", Icons.Default.Home),
                    Triple(AppScreen.STORY, "Story", Icons.Default.Shield),
                    Triple(AppScreen.PLAYLISTS, "Playlists", Icons.Default.GridView),
                    Triple(AppScreen.MUSEUM, "Museum", Icons.Default.Museum),
                    Triple(AppScreen.ACHIEVEMENTS, "Trophies", Icons.Default.EmojiEvents)
                )
                navItems.forEach { (dest, label, icon) ->
                    val selected = screen == dest || (dest == AppScreen.HOME && screen == AppScreen.UPGRADES)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.navigate(dest) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VoidObsidian,
                            selectedTextColor = OmnitrixEmerald,
                            indicatorColor = OmnitrixEmerald,
                            unselectedIconColor = MutedSage,
                            unselectedTextColor = MutedSage
                        ),
                        modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(VoidObsidian)
        ) {
            when (screen) {
                AppScreen.HOME -> HomeScreen(
                    snapshot = snapshot,
                    activeAliens = activeAliens,
                    onQuickBattle = { viewModel.startQuickBattle() },
                    onNavigate = { viewModel.navigate(it) },
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleVoice = { viewModel.toggleVoice() },
                    onUnlockMasterControl = { viewModel.unlockMasterControl10000() }
                )
                AppScreen.STORY -> StoryScreen(
                    snapshot = snapshot,
                    onLaunchMission = { viewModel.startMission(it) },
                    onUnlockEra = { viewModel.unlockEra(it) }
                )
                AppScreen.PLAYLISTS -> PlaylistsScreen(
                    snapshot = snapshot,
                    playlists = playlists,
                    onSetActive = { viewModel.setActivePlaylist(it) },
                    onUnlockPlaylist = { viewModel.unlockPlaylist(it) },
                    onRenamePlaylist = { id, name -> viewModel.renamePlaylist(id, name) },
                    onUpdateSlot = { pid, slot, aid -> viewModel.setPlaylistSlot(pid, slot, aid) },
                    onAutoFillEra = { pid, era -> viewModel.autoFillEra(pid, era) }
                )
                AppScreen.MUSEUM -> MuseumScreen(
                    snapshot = snapshot,
                    selectedIndex = museumIdx,
                    pose = museumPose,
                    backdrop = museumBackdrop,
                    onOpenAlien = { viewModel.openMuseumAlien(it) },
                    onCloseAlien = { viewModel.closeMuseumAlien() },
                    onSetPose = { viewModel.setMuseumPose(it) },
                    onSetBackdrop = { viewModel.setMuseumBackdrop(it) },
                    onPlayVoice = { viewModel.playMuseumVoice(it) },
                    onUnlockAlien = { viewModel.unlockAlien(it) },
                    onUnlockBatch = { cnt, cost -> viewModel.unlockBatch(cnt, cost) },
                    onUnlockMasterControl = { viewModel.unlockMasterControl10000() },
                    onModelRotated = { viewModel.recordModelRotation() },
                    onTestInBattle = { alien ->
                        val firstMission = StoryCatalog.MISSIONS.first()
                        viewModel.startMission(firstMission, initialAlien = alien)
                    }
                )
                AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                    snapshot = snapshot,
                    onClaim = { viewModel.claimAchievement(it) },
                    onClaimAll = { viewModel.claimAllAchievements() }
                )
                AppScreen.UPGRADES -> UpgradesScreen(
                    snapshot = snapshot,
                    activeAliens = activeAliens,
                    onBack = { viewModel.navigate(AppScreen.HOME) },
                    onUpgradeGlobal = { viewModel.upgradeGlobal(it) },
                    onUpgradeAbility = { aid, slot, cost -> viewModel.upgradeAbility(aid, slot, cost) },
                    onTouchScaleChange = { viewModel.setTouchScale(it) }
                )
                AppScreen.BATTLE -> Unit
            }

            // Floating Toast Banner for unlocks & rewards
            AnimatedVisibility(
                visible = toast != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                toast?.let { msg ->
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, OmnitrixEmerald, RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            msg,
                            style = MaterialTheme.typography.titleMedium,
                            color = OmnitrixEmerald,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
