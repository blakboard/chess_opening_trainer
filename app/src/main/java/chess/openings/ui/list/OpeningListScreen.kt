package chess.openings.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import chess.openings.ui.components.AppTopBar
import chess.openings.ui.components.OpeningCard

private val CARD_MIN_WIDTH = 340.dp
private val SEARCH_MIN_WIDTH = 320.dp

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
                // 退出当前 Activity
                (context as? android.app.Activity)?.finish()
            }) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Exit")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(CARD_MIN_WIDTH),
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SearchAndFilters(
                    searchState = viewModel.searchState,
                    state = state,
                    onClearSearch = viewModel::onClearSearch,
                    onSideSelect = viewModel::onSideSelected,
                    onFilterSelect = viewModel::onFilterSelected,
                )
            }
            if (state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) { LoadingRow() }
            }
            items(state.items, key = { it.opening.id }) { item ->
                OpeningCard(
                    opening = item.opening,
                    progress = item.progress,
                    onClick = { onOpeningClick(item.opening.id) },
                )
            }
            if (state.items.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyResult(state.criteria) }
            }
        }
    }
}

@Composable
private fun SearchAndFilters(
    searchState: TextFieldState,
    state: OpeningListUiState,
    onClearSearch: () -> Unit,
    onSideSelect: (SideFilter) -> Unit,
    onFilterSelect: (OpeningFilter) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SearchField(
                state = searchState,
                onClear = onClearSearch,
                modifier = Modifier.widthIn(min = SEARCH_MIN_WIDTH).weight(1f),
            )
        }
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
            text = summaryText(state),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun summaryText(state: OpeningListUiState): String {
    val matches = "%,d".format(LocalLocale.current.platformLocale, state.items.size)
    val total = "%,d".format(LocalLocale.current.platformLocale, state.totalCount)
    val base = "$matches / $total openings"
    return if (state.isLoading) "$base · loading openings.json…" else base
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
