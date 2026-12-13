package chess.openings.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import chess.openings.AppContainer
import chess.openings.R
import chess.openings.data.AppLanguage
import chess.openings.ui.components.AppTopBar
import chess.openings.ui.components.OpeningCard

private val CARD_MIN_WIDTH = 300.dp
private val WIDE_LAYOUT_MIN_WIDTH = 600.dp
private val SELECTOR_MIN_WIDTH = 260.dp
private val SELECTOR_MAX_WIDTH = 340.dp

@Composable
fun SideFilter.stringLabel(): String = when (this) {
    SideFilter.ALL -> stringResource(R.string.side_filter_all)
    SideFilter.WHITE -> stringResource(R.string.side_filter_white)
    SideFilter.BLACK -> stringResource(R.string.side_filter_black)
}

@Composable
fun OpeningFilter.stringLabel(): String = when (this) {
    OpeningFilter.ANY -> stringResource(R.string.opening_filter_any)
    OpeningFilter.E4 -> stringResource(R.string.opening_filter_e4)
    OpeningFilter.D4 -> stringResource(R.string.opening_filter_d4)
    OpeningFilter.OTHER -> stringResource(R.string.opening_filter_other)
}

@Composable
fun OpeningCriteria.displayLabel(): String {
    val sideText = side.stringLabel()
    val filterText = filter.stringLabel()
    return if (side == SideFilter.ALL) filterText else "$sideText · $filterText"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpeningListScreen(
    onOpeningClick: (String) -> Unit,
    viewModel: OpeningListViewModel = viewModel { OpeningListViewModel(AppContainer.repository) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = LocalContext.current
    val labels = remember(context) { OpeningTreeLabels(AppLanguage.isChinese(context)) }
    val rows = remember(state.groups, state.expandedIds, state.progress) {
        state.groups.flattenRows(state.expandedIds, state.progress)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_opening_trainer),
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                (context as? android.app.Activity)?.finish()
            }) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Exit")
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (maxWidth >= WIDE_LAYOUT_MIN_WIDTH) {
                val selectorWidth = (maxWidth * 0.32f).coerceIn(SELECTOR_MIN_WIDTH, SELECTOR_MAX_WIDTH)
                Row(Modifier.fillMaxSize()) {
                    OpeningSelectorPane(
                        state = state,
                        rows = rows,
                        labels = labels,
                        onSelectGroup = viewModel::onGroupSelect,
                        onToggleGroup = viewModel::onGroupToggle,
                        onToggleAll = viewModel::onToggleAllRoots,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .width(selectorWidth)
                            .fillMaxHeight(),
                    )
                    VerticalDivider()
                    OpeningCardsPane(
                        state = state,
                        labels = labels,
                        searchState = viewModel.searchState,
                        onClearSearch = viewModel::onClearSearch,
                        onSideSelect = viewModel::onSideSelected,
                        onFilterSelect = viewModel::onFilterSelected,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    OpeningSelectorPane(
                        state = state,
                        rows = rows,
                        labels = labels,
                        onSelectGroup = viewModel::onGroupSelect,
                        onToggleGroup = viewModel::onGroupToggle,
                        onToggleAll = viewModel::onToggleAllRoots,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .weight(0.38f)
                            .fillMaxWidth(),
                    )
                    HorizontalDivider()
                    OpeningCardsPane(
                        state = state,
                        labels = labels,
                        searchState = viewModel.searchState,
                        onClearSearch = viewModel::onClearSearch,
                        onSideSelect = viewModel::onSideSelected,
                        onFilterSelect = viewModel::onFilterSelected,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .weight(0.62f)
                            .fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun OpeningSelectorPane(
    state: OpeningListUiState,
    rows: List<OpeningTreeRow>,
    labels: OpeningTreeLabels,
    onSelectGroup: (String?) -> Unit,
    onToggleGroup: (String) -> Unit,
    onToggleAll: () -> Unit,
    onOpeningClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = labels.selectorTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onToggleAll,
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Text(
                    text = if (state.expandedIds.isEmpty()) labels.expandAll else labels.collapseAll,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "all-openings") {
                AllOpeningsRow(
                    count = state.allCount,
                    labels = labels,
                    selected = state.selectedGroup == null,
                    onClick = { onSelectGroup(null) },
                )
            }
            items(
                items = rows,
                key = { it.key },
                contentType = { row -> if (row is OpeningTreeRow.Group) 0 else 1 },
            ) { row ->
                when (row) {
                    is OpeningTreeRow.Group -> OpeningGroupRow(
                        row = row,
                        labels = labels,
                        selected = row.group.id == state.selectedGroupId,
                        onSelect = { onSelectGroup(row.group.id) },
                        onToggle = { onToggleGroup(row.group.id) },
                    )

                    is OpeningTreeRow.Item -> OpeningTreeLeafRow(
                        row = row,
                        labels = labels,
                        onClick = { onOpeningClick(row.opening.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OpeningCardsPane(
    state: OpeningListUiState,
    labels: OpeningTreeLabels,
    searchState: TextFieldState,
    onClearSearch: () -> Unit,
    onSideSelect: (SideFilter) -> Unit,
    onFilterSelect: (OpeningFilter) -> Unit,
    onOpeningClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SearchField(
                state = searchState,
                onClear = onClearSearch,
                modifier = Modifier.fillMaxWidth(),
            )
            ChipRow(
                options = SideFilter.entries,
                selected = state.criteria.side,
                labelComposable = { it.stringLabel() },
                onSelect = onSideSelect,
            )
            ChipRow(
                options = OpeningFilter.entries,
                selected = state.criteria.filter,
                labelComposable = { it.stringLabel() },
                onSelect = onFilterSelect,
            )
            Text(
                text = summaryText(state, labels),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(CARD_MIN_WIDTH),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "loading") { LoadingRow() }
            }
            items(items = state.cards, key = { it.id }) { opening ->
                OpeningCard(
                    opening = opening,
                    progress = state.progress[opening.id],
                    onClick = { onOpeningClick(opening.id) },
                )
            }
            if (state.cards.isEmpty() && !state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty") { EmptyResult(state.criteria) }
            }
        }
    }
}

@Composable
private fun summaryText(state: OpeningListUiState, labels: OpeningTreeLabels): String {
    val locale = LocalLocale.current.platformLocale
    val matches = "%,d".format(locale, state.matchCount)
    if (state.isSearching) return labels.searchSummary(matches)
    val total = "%,d".format(locale, state.scopeCount)
    return labels.summary(matches, total)
}

@Composable
private fun <T> ChipRow(
    options: List<T>,
    selected: T,
    labelComposable: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option) },
                label = { Text(labelComposable(option)) },
                leadingIcon = if (isSelected) {
                    { Icon(Icons.Filled.Done, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else {
                    null
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun SearchField(state: TextFieldState, onClear: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        state = state,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_hint_opening)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (state.text.isNotEmpty()) {
                IconButton(onClick = onClear) { Icon(Icons.Filled.Clear, contentDescription = "Clear search") }
            }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@Composable
private fun LoadingRow() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(
            stringResource(R.string.loading_openings_json),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyResult(criteria: OpeningCriteria) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Text(stringResource(R.string.no_openings_found), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(
                R.string.empty_result_msg,
                criteria.searchText,
                criteria.displayLabel()
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}