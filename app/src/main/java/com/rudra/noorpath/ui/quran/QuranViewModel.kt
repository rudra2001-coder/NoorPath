package com.rudra.noorpath.ui.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rudra.noorpath.data.repository.AyahRepository
import com.rudra.noorpath.data.repository.SurahRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SurahItem(
    val id: Int,
    val name: String,
    val arabicName: String,
    val versesCount: Int,
    val revelationPlace: String
)

data class AyahItem(
    val number: Int,
    val arabic: String,
    val translation: String
)

data class QuranUiState(
    val surahs: List<SurahItem> = emptyList(),
    val ayahs: List<AyahItem> = emptyList(),
    val selectedSurah: SurahItem? = null,
    val isLoading: Boolean = true
)

class QuranViewModel(
    private val surahRepository: SurahRepository,
    private val ayahRepository: AyahRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    init {
        loadSurahs()
    }

    private fun loadSurahs() {
        viewModelScope.launch {
            surahRepository.getAllSurah().collect { surahs ->
                _uiState.value = _uiState.value.copy(
                    surahs = surahs.map { it.toItem() },
                    isLoading = false
                )
            }
        }
    }

    fun selectSurah(surah: SurahItem) {
        _uiState.value = _uiState.value.copy(selectedSurah = surah)
        loadAyahs(surah.id)
    }

    private fun loadAyahs(surahId: Int) {
        viewModelScope.launch {
            ayahRepository.getAyahsBySurah(surahId).collect { ayahs ->
                _uiState.value = _uiState.value.copy(
                    ayahs = ayahs.map { it.toItem() }
                )
            }
        }
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedSurah = null, ayahs = emptyList())
    }

    private fun com.rudra.noorpath.domain.models.Surah.toItem() = SurahItem(
        id = id,
        name = name,
        arabicName = arabicName,
        versesCount = versesCount,
        revelationPlace = revelationPlace
    )

    private fun com.rudra.noorpath.domain.models.Ayah.toItem() = AyahItem(
        number = ayahNumber,
        arabic = arabicText,
        translation = translationEn
    )

    class Factory(
        private val surahRepository: SurahRepository,
        private val ayahRepository: AyahRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuranViewModel(surahRepository, ayahRepository) as T
        }
    }
}
