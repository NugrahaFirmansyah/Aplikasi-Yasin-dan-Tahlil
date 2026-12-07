package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioUrlMapper
import com.example.audio.QariOption
import com.example.audio.YasinAudioManager
import com.example.data.DoaItem
import com.example.data.TahlilItem
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.YasinAyah
import com.example.data.YasinRepository
import com.example.ui.theme.ReadingThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TasbihPhrase(
    val id: String,
    val arabic: String,
    val latin: String,
    val meaning: String,
    val defaultTarget: Int
)

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val contentRepo = YasinRepository()
    private val prefsRepo = UserPreferencesRepository(application.applicationContext)
    private val audioManager = YasinAudioManager(application.applicationContext, viewModelScope)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    val audioState: StateFlow<AudioPlaybackState> = audioManager.playbackState

    val yasinAyahs: List<YasinAyah> = contentRepo.yasinAyahs
    val tahlilItems: List<TahlilItem> = contentRepo.tahlilItems
    val doaItems: List<DoaItem> = contentRepo.doaItems
    val bismillahArabic: String = contentRepo.bismillahArabic
    val bismillahLatin: String = contentRepo.bismillahLatin
    val bismillahTranslation: String = contentRepo.bismillahTranslation

    // Inline counters inside Tahlil cards (keyed by TahlilItem.id)
    private val _inlineTahlilCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val inlineTahlilCounts: StateFlow<Map<String, Int>> = _inlineTahlilCounts.asStateFlow()

    // Search query for Yasin ayahs
    private val _yasinSearchQuery = MutableStateFlow("")
    val yasinSearchQuery: StateFlow<String> = _yasinSearchQuery.asStateFlow()

    // Selected Tasbih dzikir phrase
    val tasbihPhrases: List<TasbihPhrase> = listOf(
        TasbihPhrase(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللّٰهِ",
            latin = "Subḥānallāh",
            meaning = "Mahasuci Allah",
            defaultTarget = 33
        ),
        TasbihPhrase(
            id = "alhamdulillah",
            arabic = "اَلْحَمْدُ لِلّٰهِ",
            latin = "Alḥamdulillāh",
            meaning = "Segala puji bagi Allah",
            defaultTarget = 33
        ),
        TasbihPhrase(
            id = "allahuakbar",
            arabic = "اَللّٰهُ أَكْبَرُ",
            latin = "Allāhu Akbar",
            meaning = "Allah Mahabesar",
            defaultTarget = 33
        ),
        TasbihPhrase(
            id = "tahlil",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            latin = "Lā ilāha illallāh",
            meaning = "Tiada Tuhan selain Allah",
            defaultTarget = 100
        ),
        TasbihPhrase(
            id = "istighfar",
            arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
            latin = "Astaghfirullāhal-'aẓīm",
            meaning = "Aku memohon ampun kepada Allah Yang Mahaagung",
            defaultTarget = 33
        ),
        TasbihPhrase(
            id = "shalawat",
            arabic = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ",
            latin = "Allāhumma ṣalli 'alā sayyidinā Muḥammad",
            meaning = "Ya Allah, limpahkan shalawat atas Nabi Muhammad",
            defaultTarget = 100
        )
    )

    private val _selectedPhraseIndex = MutableStateFlow(0)
    val selectedPhraseIndex: StateFlow<Int> = _selectedPhraseIndex.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.collectLatest { prefs ->
                audioManager.updateQari(prefs.qariOption)
                audioManager.setPlaybackSpeed(prefs.audioSpeed)
            }
        }
    }

    fun selectTasbihPhrase(index: Int) {
        if (index in tasbihPhrases.indices) {
            _selectedPhraseIndex.value = index
        }
    }

    fun updateYasinSearch(query: String) {
        _yasinSearchQuery.value = query
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
    }

    fun setShowLatin(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLatin(show) }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTranslation(show) }
    }

    fun setKeepScreenOn(keepOn: Boolean) {
        viewModelScope.launch { prefsRepo.setKeepScreenOn(keepOn) }
    }

    fun setThemeMode(mode: ReadingThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setQariOption(qari: QariOption) {
        viewModelScope.launch {
            prefsRepo.setQariOption(qari)
            audioManager.updateQari(qari)
            val active = audioState.value.activeTrack
            if (active != null && audioState.value.isPlaying) {
                when {
                    active.yasinAyahNumber != null -> playYasinFromAyah(active.yasinAyahNumber, qari)
                    active.tahlilStepNumber != null -> playTahlilFromStep(active.tahlilStepNumber, qari)
                }
            }
        }
    }

    fun setAudioSpeed(speed: Float) {
        viewModelScope.launch {
            prefsRepo.setAudioSpeed(speed)
            audioManager.setPlaybackSpeed(speed)
        }
    }

    fun toggleArabicOnlyFocus() {
        val current = preferences.value
        val isCurrentlyFocus = !current.showLatin && !current.showTranslation
        viewModelScope.launch {
            if (isCurrentlyFocus) {
                prefsRepo.setShowLatin(true)
                prefsRepo.setShowTranslation(true)
            } else {
                prefsRepo.setShowLatin(false)
                prefsRepo.setShowTranslation(false)
            }
        }
    }

    fun markLastReadYasin(ayahNumber: Int) {
        viewModelScope.launch { prefsRepo.setLastReadYasinAyah(ayahNumber) }
    }

    fun markLastReadTahlil(stepNumber: Int) {
        viewModelScope.launch { prefsRepo.setLastReadTahlilStep(stepNumber) }
    }

    fun toggleBookmarkYasin(ayahNumber: Int) {
        viewModelScope.launch { prefsRepo.toggleBookmarkYasinAyah(ayahNumber) }
    }

    fun incrementInlineTahlilCount(itemId: String, maxTarget: Int) {
        _inlineTahlilCounts.update { current ->
            val prev = current[itemId] ?: 0
            val next = if (prev >= maxTarget) 0 else prev + 1
            current + (itemId to next)
        }
    }

    fun resetInlineTahlilCount(itemId: String) {
        _inlineTahlilCounts.update { it + (itemId to 0) }
    }

    fun incrementTasbih() {
        viewModelScope.launch { prefsRepo.incrementTasbih() }
    }

    fun resetTasbih() {
        viewModelScope.launch { prefsRepo.resetTasbih() }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { prefsRepo.setTasbihTarget(target) }
    }

    // Audio Actions
    fun playYasinFromAyah(ayahNumber: Int = 1, qariOverride: QariOption? = null) {
        val active = audioState.value.activeTrack
        if (qariOverride == null && active?.yasinAyahNumber == ayahNumber) {
            audioManager.togglePlayPause()
            return
        }
        val qari = qariOverride ?: preferences.value.qariOption
        val queue = AudioUrlMapper.buildYasinQueue(yasinAyahs, qari)
        val index = (ayahNumber - 1).coerceIn(0, queue.lastIndex)
        audioManager.playQueue(queue, index)
    }

    fun playTahlilFromStep(stepNumber: Int = 1, qariOverride: QariOption? = null) {
        val active = audioState.value.activeTrack
        if (qariOverride == null && active?.tahlilStepNumber == stepNumber) {
            audioManager.togglePlayPause()
            return
        }
        val qari = qariOverride ?: preferences.value.qariOption
        val queue = AudioUrlMapper.buildTahlilQueue(tahlilItems, qari)
        val index = tahlilItems.indexOfFirst { it.stepNumber == stepNumber }.coerceAtLeast(0)
        audioManager.playQueue(queue, index)
    }

    fun playDoa(doa: DoaItem) {
        val active = audioState.value.activeTrack
        if (active?.doaId == doa.id) {
            audioManager.togglePlayPause()
            return
        }
        audioManager.playSingle(AudioUrlMapper.buildDoaTrack(doa))
    }

    fun toggleAudioPlayPause() {
        audioManager.togglePlayPause()
    }

    fun skipNextAudio() {
        audioManager.skipNext()
    }

    fun skipPreviousAudio() {
        audioManager.skipPrevious()
    }

    fun stopAudio() {
        audioManager.stop()
    }

    fun clearAudioError() {
        audioManager.clearError()
    }

    fun downloadYasinOffline() {
        audioManager.downloadYasinOffline(preferences.value.qariOption)
    }

    override fun onCleared() {
        audioManager.release()
        super.onCleared()
    }
}
