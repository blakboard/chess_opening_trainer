package chess.openings.ui.list

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import chess.openings.data.Opening
import chess.openings.data.OpeningProgress
import chess.openings.data.OpeningRepository
import chess.openings.model.PieceColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val E4_FIRST_MOVE = "e2e4"
private const val D4_FIRST_MOVE = "d2d4"

/** Which side of the board you train: the "Play as White / Play as Black" chips. */
enum class SideFilter(val label: String) {
    ALL("All"),
    WHITE("Play as White"),
    BLACK("Play as Black");

    fun matches(opening: Opening): Boolean = when (this) {
        ALL -> true
        WHITE -> opening.side == PieceColor.WHITE
        BLACK -> opening.side == PieceColor.BLACK
    }
}

/** First move of the line: the second row of chips. */
enum class OpeningFilter(val label: String) {
    ANY("Any move"),
    E4("1.e4"),
    D4("1.d4"),
    OTHER("Other");

    fun matches(opening: Opening): Boolean = when (this) {
        ANY -> true
        E4 -> opening.firstMove == E4_FIRST_MOVE
        D4 -> opening.firstMove == D4_FIRST_MOVE
        OTHER -> opening.firstMove != E4_FIRST_MOVE && opening.firstMove != D4_FIRST_MOVE
    }
}

data class OpeningCriteria(
    val filter: OpeningFilter = OpeningFilter.ANY,
    val side: SideFilter = SideFilter.ALL,
    val searchText: String = "",
) {
    fun matches(opening: Opening): Boolean =
        filter.matches(opening) && side.matches(opening) && matchesSearch(opening)

    private fun matchesSearch(opening: Opening): Boolean =
        searchText.isBlank() ||
            opening.name.contains(searchText, ignoreCase = true) ||
            opening.eco?.contains(searchText, ignoreCase = true) == true ||
            opening.lines.any { it.san.contains(searchText, ignoreCase = true) }

    val label: String
        get() = if (side == SideFilter.ALL) filter.label else "${side.label} · ${filter.label}"
}

data class OpeningListItem(val opening: Opening, val progress: OpeningProgress?)

data class OpeningListUiState(
    val criteria: OpeningCriteria,
    val items: List<OpeningListItem>,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
)

class OpeningListViewModel(private val repository: OpeningRepository) : ViewModel() {
    val searchState = TextFieldState()
    private val sideFilter = MutableStateFlow(SideFilter.ALL)
    private val moveFilter = MutableStateFlow(OpeningFilter.ANY)
    private val searchText = snapshotFlow { searchState.text.toString().trim() }

    private val criteria = combine(sideFilter, moveFilter, searchText) { side, move, text ->
        OpeningCriteria(filter = move, side = side, searchText = text)
    }

    val uiState: StateFlow<OpeningListUiState> = combine(
        criteria,
        repository.progress,
        repository.openings,
        repository.isLoadingOpenings,
    ) { selected, progress, openings, isLoading ->
        buildState(selected, progress, openings, isLoading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = buildState(
            criteria = OpeningCriteria(),
            progress = repository.progress.value,
            openings = repository.openings.value,
            isLoading = repository.isLoadingOpenings.value,
        ),
    )

    fun onFilterSelected(selected: OpeningFilter) {
        moveFilter.value = selected
    }

    fun onSideSelected(selected: SideFilter) {
        sideFilter.value = selected
    }

    fun onClearSearch() {
        searchState.clearText()
    }

    private fun buildState(
        criteria: OpeningCriteria,
        progress: Map<String, OpeningProgress>,
        openings: List<Opening>,
        isLoading: Boolean,
    ) = OpeningListUiState(
        criteria = criteria,
        items = openings.filter(criteria::matches).map { OpeningListItem(it, progress[it.id]) },
        totalCount = openings.size,
        isLoading = isLoading,
    )
}