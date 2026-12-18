package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.OmniVoiceAndSfxEngine
import com.example.data.db.GameRepository
import com.example.data.db.OmniHeroDatabase
import com.example.data.model.AlienDefinition
import com.example.data.model.AppScreen
import com.example.data.model.MuseumBackdrop
import com.example.data.model.MuseumPose
import com.example.data.model.OmniArchive10000
import com.example.data.model.PlayerSnapshot
import com.example.data.model.PlaylistModel
import com.example.data.model.SeriesEra
import com.example.data.model.StatKey
import com.example.data.model.StoryCatalog
import com.example.data.model.StoryMission
import com.example.data.model.VillainDefinition
import com.example.engine3d.BattleCallbacks
import com.example.engine3d.BattleSceneController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VoiceCaption(val speaker: String, val text: String)

data class MissionRewardSummary(
    val mission: StoryMission,
    val victory: Boolean,
    val stars: Int,
    val score: Int,
    val kills: Int,
    val maxCombo: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val unlockedAlienName: String?,
    val unlockedPlaylistSlot: Int?
)

class OmniHeroViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = OmniHeroDatabase.getInstance(application).gameDao()
    private val repo = GameRepository(dao)

    private val _voiceCaption = MutableStateFlow<VoiceCaption?>(null)
    val voiceCaption: StateFlow<VoiceCaption?> = _voiceCaption.asStateFlow()

    val audioEngine = OmniVoiceAndSfxEngine(application) { speaker, text ->
        _voiceCaption.value = VoiceCaption(speaker, text)
    }

    val snapshot: StateFlow<PlayerSnapshot> = repo.snapshotFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerSnapshot())

    val playlists: StateFlow<List<PlaylistModel>> = repo.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeBattle = MutableStateFlow<BattleSceneController?>(null)
    val activeBattle: StateFlow<BattleSceneController?> = _activeBattle.asStateFlow()

    private val _battleReward = MutableStateFlow<MissionRewardSummary?>(null)
    val battleReward: StateFlow<MissionRewardSummary?> = _battleReward.asStateFlow()

    private val _selectedMuseumIndex = MutableStateFlow<Int?>(null)
    val selectedMuseumIndex: StateFlow<Int?> = _selectedMuseumIndex.asStateFlow()

    private val _museumPose = MutableStateFlow(MuseumPose.IDLE)
    val museumPose: StateFlow<MuseumPose> = _museumPose.asStateFlow()

    private val _museumBackdrop = MutableStateFlow(MuseumBackdrop.OMNITRIX_LAB)
    val museumBackdrop: StateFlow<MuseumBackdrop> = _museumBackdrop.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            snapshot.collect { snap ->
                audioEngine.soundEnabled = snap.soundEnabled
                audioEngine.voiceEnabled = snap.voiceEnabled
            }
        }
    }

    fun navigate(screen: AppScreen) {
        audioEngine.playDialClick()
        _currentScreen.value = screen
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(2600)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    fun clearCaptionAfterDelay() {
        viewModelScope.launch {
            delay(3600)
            _voiceCaption.value = null
        }
    }

    fun activePlaylistAliens(): List<AlienDefinition> {
        val snap = snapshot.value
        val active = playlists.value.firstOrNull { it.id == snap.activePlaylistId }
            ?: playlists.value.firstOrNull()
        val ids = active?.alienIds ?: (1..10).map { OmniArchive10000.alienIdForIndex(it) }
        return ids.map { OmniArchive10000.getById(it) }
    }

    fun startMission(mission: StoryMission, initialAlien: AlienDefinition? = null) {
        val snap = snapshot.value
        val startAlien = initialAlien ?: activePlaylistAliens().first()
        _battleReward.value = null
        val ctrl = BattleSceneController(
            mission = mission,
            initialAlien = startAlien,
            energyBonus = (snap.globalEnergyLevel - 1) * 18f,
            rechargeBonus = (snap.globalRechargeLevel - 1) * 1.0f,
            shockwaveBonus = (snap.globalShockwaveLevel - 1) * 1.0f,
            callbacks = object : BattleCallbacks {
                override fun onAlienTransform(alien: AlienDefinition) {
                    audioEngine.playTransformSlam()
                    audioEngine.speak(alien.voice.characterName, alien.voice.transformQuote, alien.voice.pitch, alien.voice.rate)
                    viewModelScope.launch {
                        repo.recordAlienTransform(alien.id)
                        repo.incrementStat(StatKey.VOICE_LINES_PLAYED, 1)
                    }
                }

                override fun onKill(alienId: String, isBoss: Boolean, damageDealt: Int) {
                    if (isBoss) audioEngine.playBossRoar() else audioEngine.playCoin()
                    viewModelScope.launch {
                        repo.recordBattleKill(alienId, isBoss, damageDealt)
                    }
                }

                override fun onCombo(combo: Int) {
                    viewModelScope.launch { repo.recordMaxCombo(combo) }
                }

                override fun onStrikeSound(combo: Int) {
                    audioEngine.playStrikeHit(combo)
                }

                override fun onSpecialUsed(alien: AlienDefinition) {
                    audioEngine.playSpecialBlast()
                    audioEngine.speak(alien.voice.characterName, alien.voice.specialQuote, alien.voice.pitch, alien.voice.rate, interrupt = false)
                    viewModelScope.launch {
                        repo.incrementStat(StatKey.SPECIALS_USED, 1)
                        repo.incrementStat(StatKey.VOICE_LINES_PLAYED, 1)
                    }
                }

                override fun onUltimateUsed(alien: AlienDefinition) {
                    audioEngine.playUltimateNova()
                    audioEngine.speak(alien.voice.characterName, "Ultimate surge! ${alien.voice.victoryQuote}", alien.voice.pitch, alien.voice.rate)
                    viewModelScope.launch {
                        repo.incrementStat(StatKey.ULTIMATES_USED, 1)
                        repo.incrementStat(StatKey.VOICE_LINES_PLAYED, 1)
                    }
                }

                override fun onDodgeUsed() {
                    audioEngine.playDodge()
                    viewModelScope.launch { repo.incrementStat(StatKey.DODGES_USED, 1) }
                }

                override fun onBossSpawned(villain: VillainDefinition) {
                    audioEngine.playBossRoar()
                    audioEngine.speak(villain.name, villain.introLine, villain.voicePitch, villain.voiceRate)
                    viewModelScope.launch { repo.incrementStat(StatKey.VOICE_LINES_PLAYED, 1) }
                }

                override fun onMissionEnded(victory: Boolean, stars: Int, score: Int, kills: Int, maxCombo: Int) {
                    if (victory) {
                        audioEngine.playVictory()
                        audioEngine.speak(mission.victoryDialogue.speaker, mission.victoryDialogue.text, mission.victoryDialogue.pitch, mission.victoryDialogue.rate)
                        val bonusCoins = mission.coinReward + (stars * 30) + (kills * 5)
                        val bonusXp = mission.xpReward + (stars * 25)
                        val unlockName = mission.firstClearUnlockAlienId?.let { OmniArchive10000.getById(it).name }
                        viewModelScope.launch {
                            repo.completeMission(
                                mission.id, stars, bonusCoins, bonusXp,
                                mission.firstClearUnlockAlienId, mission.firstClearUnlockPlaylistSlot
                            )
                        }
                        _battleReward.value = MissionRewardSummary(
                            mission, true, stars, score, kills, maxCombo, bonusCoins, bonusXp,
                            unlockName, mission.firstClearUnlockPlaylistSlot
                        )
                    } else {
                        audioEngine.speak("Azmuth", "Fallback protocol engaged. Upgrade your aliens and strike again!", 0.85f, 0.94f)
                        _battleReward.value = MissionRewardSummary(mission, false, 0, score, kills, maxCombo, 25, 20, null, null)
                    }
                }
            }
        )
        _activeBattle.value = ctrl
        _currentScreen.value = AppScreen.BATTLE
        val firstLine = mission.introDialogue.firstOrNull()
        if (firstLine != null) {
            audioEngine.speak(firstLine.speaker, firstLine.text, firstLine.pitch, firstLine.rate)
        }
        clearCaptionAfterDelay()
    }

    fun exitBattle() {
        _activeBattle.value = null
        _battleReward.value = null
        _currentScreen.value = AppScreen.STORY
    }

    fun startQuickBattle() {
        val nextMission = StoryCatalog.MISSIONS.firstOrNull { (snapshot.value.missionStars[it.id] ?: 0) == 0 }
            ?: StoryCatalog.MISSIONS.first()
        startMission(nextMission)
    }

    // Playlist actions
    fun setActivePlaylist(id: Int) = viewModelScope.launch {
        repo.setActivePlaylist(id)
        audioEngine.playDialClick()
        showToast("Playlist #$id set active for combat!")
    }

    fun unlockPlaylist(id: Int) = viewModelScope.launch {
        if (repo.unlockPlaylist(id)) {
            audioEngine.playAchievement()
            showToast("Unlocked Playlist Slot #$id!")
        } else {
            showToast("Need more Omnitrix Cores to unlock this slot.")
        }
    }

    fun renamePlaylist(id: Int, name: String) = viewModelScope.launch {
        repo.renamePlaylist(id, name)
        showToast("Playlist renamed!")
    }

    fun setPlaylistSlot(playlistId: Int, slotIndex: Int, alienId: String) = viewModelScope.launch {
        repo.updatePlaylistSlot(playlistId, slotIndex, alienId)
        audioEngine.playDialClick()
        showToast("Slot ${slotIndex + 1} updated!")
    }

    fun autoFillEra(playlistId: Int, era: SeriesEra) = viewModelScope.launch {
        repo.autoFillPlaylistByEra(playlistId, era)
        audioEngine.playTransformSlam()
        showToast("Auto-filled with ${era.shortName} squad!")
    }

    // Archive 10,000 unlocks
    fun unlockAlien(index1Based: Int) = viewModelScope.launch {
        val alien = OmniArchive10000.getByIndex(index1Based)
        if (repo.unlockAlienByIndex(index1Based, true)) {
            audioEngine.playAchievement()
            audioEngine.speak(alien.name, alien.voice.transformQuote, alien.voice.pitch, alien.voice.rate)
            showToast("Unlocked ${alien.name} (#$index1Based)!")
        } else {
            showToast("Need ${alien.unlockCost} Cores to unlock ${alien.name}.")
        }
    }

    fun unlockBatch(count: Int, cost: Int) = viewModelScope.launch {
        val n = repo.unlockBatchArchive(count, cost)
        if (n > 0) {
            audioEngine.playAchievement()
            showToast("Unlocked $n new Omnitrix DNA specimens!")
        } else {
            showToast("Need $cost Cores for this DNA batch.")
        }
    }

    fun unlockMasterControl10000() = viewModelScope.launch {
        repo.unlockAll10000MasterControl()
        audioEngine.playVictory()
        audioEngine.speak("Azmuth", "Master Control engaged! All ten thousand alien specimens are now unlocked!", 0.85f, 0.94f)
        showToast("MASTER CONTROL: All 10,000 aliens & 6 playlists unlocked!")
    }

    fun unlockEra(era: SeriesEra) = viewModelScope.launch {
        if (repo.unlockEraCoreAliens(era)) {
            audioEngine.playVictory()
            showToast("Unlocked all ${era.displayName} core aliens!")
        } else {
            showToast("Need ${era.unlockCost} Cores.")
        }
    }

    // Museum
    fun openMuseumAlien(index1Based: Int) {
        _selectedMuseumIndex.value = index1Based
        _museumPose.value = MuseumPose.IDLE
        audioEngine.playDialClick()
        viewModelScope.launch { repo.incrementStat(StatKey.MUSEUM_VIEWS, 1) }
    }

    fun closeMuseumAlien() {
        _selectedMuseumIndex.value = null
    }

    fun setMuseumPose(pose: MuseumPose) {
        _museumPose.value = pose
        audioEngine.playDialClick()
    }

    fun setMuseumBackdrop(backdrop: MuseumBackdrop) {
        _museumBackdrop.value = backdrop
    }

    fun playMuseumVoice(alien: AlienDefinition) {
        audioEngine.speak(alien.voice.characterName, alien.voice.museumQuote, alien.voice.pitch, alien.voice.rate)
        viewModelScope.launch { repo.incrementStat(StatKey.VOICE_LINES_PLAYED, 1) }
        clearCaptionAfterDelay()
    }

    fun recordModelRotation() = viewModelScope.launch {
        repo.incrementStat(StatKey.MODEL_ROTATIONS, 1)
    }

    // Upgrades & Settings
    fun upgradeAbility(alienId: String, slot: Int, cost: Int) = viewModelScope.launch {
        if (repo.upgradeAbility(alienId, slot, cost)) {
            audioEngine.playAchievement()
            showToast("Ability upgraded!")
        } else {
            showToast("Not enough Cores or already maxed.")
        }
    }

    fun upgradeGlobal(idx: Int) = viewModelScope.launch {
        if (repo.upgradeGlobalStat(idx)) {
            audioEngine.playAchievement()
            showToast("Omnitrix hardware upgraded!")
        } else {
            showToast("Not enough Cores or already maxed.")
        }
    }

    fun claimAchievement(id: String) = viewModelScope.launch {
        val reward = repo.claimAchievement(id)
        if (reward > 0) {
            audioEngine.playAchievement()
            showToast("Achievement claimed! +$reward Cores")
        }
    }

    fun claimAllAchievements() = viewModelScope.launch {
        val reward = repo.claimAllAchievements(snapshot.value)
        if (reward > 0) {
            audioEngine.playVictory()
            showToast("Claimed all ready rewards! +$reward Cores")
        } else {
            showToast("No unclaimed achievements ready yet.")
        }
    }

    fun toggleSound() = viewModelScope.launch { repo.toggleSound() }
    fun toggleVoice() = viewModelScope.launch { repo.toggleVoice() }
    fun setTouchScale(s: Float) = viewModelScope.launch { repo.setTouchScale(s) }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
