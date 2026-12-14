package chess.openings.ui.eco

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import chess.openings.data.EcoCode
import chess.openings.data.EcoVolume
import chess.openings.data.Opening
import chess.openings.data.OpeningProgress
import chess.openings.data.OpeningRepository
import chess.openings.data.ecoCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DEFAULT_ECO_NUMBER = 50

/**
 * Five lines, one per ECO volume. Only the active line decides the code that is
 * shown, so the screen always has exactly one selected code like C50.
 */
data class EcoBrowseUiState(
    val activeVolume: EcoVolume = EcoVolume.C,
    val numbers: Map<EcoVolume, Int> = EcoVolume.entries.associateWith { DEFAULT_ECO_NUMBER },
    val openings: List<Opening> = emptyList(),
    val progress: Map<String, OpeningProgress> = emptyMap(),
    val isLoading: Boolean = true,
) {
    val code: EcoCode get() = EcoCode(activeVolume, numbers.getValue(activeVolume))
}

class EcoBrowseViewModel(private val repository: OpeningRepository) : ViewModel() {
    private val activeVolume = MutableStateFlow(EcoVolume.C)
    private val numbers = MutableStateFlow(EcoVolume.entries.associateWith { DEFAULT_ECO_NUMBER })

    private val initial = EcoBrowseUiState(
        activeVolume = activeVolume.value,
        numbers = numbers.value,
        openings = repository.openings.value.openingsFor(EcoCode(EcoVolume.C, DEFAULT_ECO_NUMBER)),
        progress = repository.progress.value,
        isLoading = repository.isLoadingOpenings.value,
    )

    val uiState: StateFlow<EcoBrowseUiState> = combine(
        activeVolume,
        numbers,
        repository.openings,
        repository.progress,
        repository.isLoadingOpenings,
    ) { volume, values, openings, progress, isLoading ->
        val code = EcoCode(volume, values.getValue(volume))
        EcoBrowseUiState(
            activeVolume = volume,
            numbers = values,
            openings = openings.openingsFor(code),
            progress = progress,
            isLoading = isLoading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = initial,
    )

    fun onVolumeSelected(volume: EcoVolume) {
        activeVolume.value = volume
    }

    /** Moving a line selects it, so the code under the thumb is the code on screen. */
    fun onNumberChange(volume: EcoVolume, number: Int) {
        val clamped = number.coerceIn(EcoCode.MIN_NUMBER, EcoCode.MAX_NUMBER)
        numbers.update { it + (volume to clamped) }
        activeVolume.value = volume
    }
}

private fun List<Opening>.openingsFor(code: EcoCode): List<Opening> = filter { it.ecoCode == code }
    .sortedWith(compareByDescending<Opening> { it.popularity ?: 0 }.thenBy { it.name.lowercase() })