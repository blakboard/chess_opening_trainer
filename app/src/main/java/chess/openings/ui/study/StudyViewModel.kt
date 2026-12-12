package chess.openings.ui.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import chess.openings.data.Opening
import chess.openings.data.OpeningLine
import chess.openings.data.OpeningRepository
import chess.openings.model.ChessPosition
import chess.openings.ui.requireOpening
import chess.openings.ui.sound.SoundPlayer
import chess.openings.ui.sound.soundFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StudyUiState(val opening: Opening, val lineIndex: Int = 0, val moveIndex: Int = 0) {
    val line: OpeningLine get() = opening.lines[lineIndex]
    val position: ChessPosition = ChessPosition.after(line.moves.take(moveIndex))
    val lastMove: String? get() = line.moves.getOrNull(moveIndex - 1)
    val canGoBack: Boolean get() = moveIndex > 0
    val canGoForward: Boolean get() = moveIndex < line.moves.size
}

class StudyViewModel(
    savedStateHandle: SavedStateHandle,
    repository: OpeningRepository,
    private val sounds: SoundPlayer,
) : ViewModel() {
    private val opening = repository.requireOpening(savedStateHandle)
    private val _uiState = MutableStateFlow(StudyUiState(opening))
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    fun goToStart() = goTo(0)

    fun goBack() = goTo(_uiState.value.moveIndex - 1)

    fun goForward() = goTo(_uiState.value.moveIndex + 1)

    fun goToEnd() = goTo(_uiState.value.line.moves.size)

    fun goTo(moveIndex: Int) {
        val state = _uiState.value
        val target = moveIndex.coerceIn(0, state.line.moves.size)
        playStepSound(state, target)
        _uiState.update { it.copy(moveIndex = target) }
    }

    fun selectLine(lineIndex: Int) {
        _uiState.update { state ->
            val selected = state.copy(lineIndex = lineIndex.coerceIn(0, opening.lines.lastIndex))
            selected.copy(moveIndex = state.moveIndex.coerceAtMost(selected.line.moves.size))
        }
    }

    private fun playStepSound(state: StudyUiState, target: Int) {
        if (target == state.moveIndex) return
        val stepIndex = if (target > state.moveIndex) target - 1 else target
        val move = state.line.moves.getOrNull(stepIndex) ?: return
        val before = if (target == state.moveIndex + 1) {
            state.position
        } else {
            ChessPosition.after(state.line.moves.take(stepIndex))
        }
        sounds.play(before.soundFor(move))
    }
}
