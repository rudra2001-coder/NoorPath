package com.rudra.noorpath.ui.quran

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.rudra.noorpath.data.repository.AyahRepository
import com.rudra.noorpath.data.repository.AudioRepository
import com.rudra.noorpath.domain.models.Ayah
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuranAudioUiState(
    val isPlaying: Boolean = false,
    val currentAyah: Ayah? = null,
    val playbackSpeed: Float = 1.0f,
    val isAudioAvailable: Boolean = true
)

@HiltViewModel
class QuranAudioViewModel @Inject constructor(
    private val ayahRepository: AyahRepository,
    private val audioRepository: AudioRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranAudioUiState())
    val uiState: StateFlow<QuranAudioUiState> = _uiState.asStateFlow()

    private var exoPlayer: ExoPlayer? = null

    fun initializePlayer() {
        exoPlayer = ExoPlayer.Builder(context).build()
    }

    fun playAyah(ayah: Ayah) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                currentAyah = ayah,
                isPlaying = true
            )
            
            exoPlayer?.let { player ->
                val mediaItem = MediaItem.fromUri(android.net.Uri.parse("asset:///audio/ayah_${ayah.id}.mp3"))
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
            }
        }
    }

    fun pausePlayback() {
        exoPlayer?.pause()
        _uiState.value = _uiState.value.copy(isPlaying = false)
    }

    fun resumePlayback() {
        exoPlayer?.play()
        _uiState.value = _uiState.value.copy(isPlaying = true)
    }

    fun stopPlayback() {
        exoPlayer?.stop()
        _uiState.value = _uiState.value.copy(
            isPlaying = false,
            currentAyah = null
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer?.setPlaybackSpeed(speed)
        _uiState.value = _uiState.value.copy(playbackSpeed = speed)
    }

    fun playNextAyah() {
        viewModelScope.launch {
            val currentAyah = _uiState.value.currentAyah ?: return@launch
            val nextAyah = ayahRepository.getAyahById(currentAyah.id + 1)
            nextAyah?.let { playAyah(it) }
        }
    }

    fun playPreviousAyah() {
        viewModelScope.launch {
            val currentAyah = _uiState.value.currentAyah ?: return@launch
            val previousAyah = ayahRepository.getAyahById(currentAyah.id - 1)
            previousAyah?.let { playAyah(it) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        exoPlayer?.release()
    }
}
