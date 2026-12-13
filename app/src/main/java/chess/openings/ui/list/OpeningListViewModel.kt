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
import kotlinx.coroutines.flow.update

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val E4_FIRST_MOVE = "e2e4"
private const val D4_FIRST_MOVE = "d2d4"

/** Which side of the board you train: the "Play as White / Play as Black" chips. */
enum class SideFilter {
    ALL,
    WHITE,
    BLACK
}

fun SideFilter.matches(opening: Opening): Boolean = when (this) {
    SideFilter.ALL -> true
    SideFilter.WHITE -> opening.side == PieceColor.WHITE
    SideFilter.BLACK -> opening.side == PieceColor.BLACK
}

/** First move of the line: the second row of chips. */
enum class OpeningFilter {
    ANY,
    E4,
    D4,
    OTHER
}

fun OpeningFilter.matches(opening: Opening): Boolean = when (this) {
    OpeningFilter.ANY -> true
    OpeningFilter.E4 -> opening.firstMove == E4_FIRST_MOVE
    OpeningFilter.D4 -> opening.firstMove == D4_FIRST_MOVE
    OpeningFilter.OTHER -> opening.firstMove != E4_FIRST_MOVE && opening.firstMove != D4_FIRST_MOVE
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
}

/**
 * The screen is split in two: the selector on the left walks [groups], the card
 * grid on the right shows [cards] — the openings of the selected group, or the
 * search hits, always narrowed by the side and first-move chips.
 */
data class OpeningListUiState(
    val criteria: OpeningCriteria,
    val groups: List<OpeningGroup> = emptyList(),
    val selectedGroupId: String? = null,
    val selectedGroup: OpeningGroup? = null,
    val cards: List<Opening> = emptyList(),
    val expandedIds: Set<String> = emptySet(),
    val progress: Map<String, OpeningProgress> = emptyMap(),
    val isSearching: Boolean = false,
    val matchCount: Int = 0,
    val scopeCount: Int = 0,
    val allCount: Int = 0,
    val isLoading: Boolean = false,
)

private data class LibraryState(
    val criteria: OpeningCriteria,
    val progress: Map<String, OpeningProgress>,
    val openings: List<Opening>,
    val isLoading: Boolean,
)

class OpeningListViewModel(private val repository: OpeningRepository) : ViewModel() {
    val searchState = TextFieldState()
    private val sideFilter = MutableStateFlow(SideFilter.ALL)
    private val moveFilter = MutableStateFlow(OpeningFilter.ANY)
    private val expandedGroups = MutableStateFlow<Set<String>>(emptySet())
    private val selectedGroup = MutableStateFlow<String?>(null)
    private val searchText = snapshotFlow { searchState.text.toString().trim() }

    private val criteria = combine(sideFilter, moveFilter, searchText) { side, move, text ->
        OpeningCriteria(filter = move, side = side, searchText = text)
    }

    private val library = combine(
        criteria,
        repository.progress,
        repository.openings,
        repository.isLoadingOpenings,
    ) { selected, progress, openings, isLoading ->
        LibraryState(selected, progress, openings, isLoading)
    }

    val uiState: StateFlow<OpeningListUiState> = combine(
        library,
        expandedGroups,
        selectedGroup,
    ) { state, expanded, groupId ->
        buildState(state, expanded, groupId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = buildState(
            state = LibraryState(
                criteria = OpeningCriteria(),
                progress = repository.progress.value,
                openings = repository.openings.value,
                isLoading = repository.isLoadingOpenings.value,
            ),
            expanded = emptySet(),
            selectedGroupId = null,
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

    fun onGroupToggle(groupId: String) {
        expandedGroups.update { current ->
            if (groupId in current) current - groupId else current + groupId
        }
    }

    /** Selecting a group also opens it, so the leaves of the branch become visible. */
    fun onGroupSelect(groupId: String?) {
        selectedGroup.value = groupId
        if (groupId != null) {
            expandedGroups.update { it + groupId }
        }
    }

    /** Opens or closes the five first-move groups, never the families inside them. */
    fun onToggleAllRoots() {
        expandedGroups.update { current ->
            if (current.isEmpty()) OpeningTree.rootIds else emptySet()
        }
    }

    private fun buildState(
        state: LibraryState,
        expanded: Set<String>,
        selectedGroupId: String?,
    ): OpeningListUiState {
        val criteria = state.criteria
        val scope = state.openings.filter { criteria.side.matches(it) && criteria.filter.matches(it) }
        val groups = OpeningTree.build(scope)
        val selected = selectedGroupId?.let { groups.findGroup(it) }
        val searching = criteria.searchText.isNotBlank()

        val pool = if (searching) scope else selected?.openingsDeep() ?: scope
        val cards = pool
            .filter(criteria::matches)
            .sortedWith(compareByDescending<Opening> { it.popularity ?: 0 }.thenBy { it.name.lowercase() })

        return OpeningListUiState(
            criteria = criteria,
            groups = groups,
            selectedGroupId = selectedGroupId,
            selectedGroup = selected,
            cards = cards,
            expandedIds = expanded,
            progress = state.progress,
            isSearching = searching,
            matchCount = cards.size,
            scopeCount = if (searching) cards.size else selected?.count ?: scope.size,
            allCount = scope.size,
            isLoading = state.isLoading,
        )
    }
}