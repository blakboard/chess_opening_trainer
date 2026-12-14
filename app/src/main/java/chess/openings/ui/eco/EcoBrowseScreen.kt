package chess.openings.ui.eco

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import chess.openings.AppContainer
import chess.openings.R
import chess.openings.data.EcoCode
import chess.openings.data.EcoVolume
import chess.openings.ui.components.AppTopBar
import chess.openings.ui.components.OpeningCard
import kotlin.math.roundToInt

private val CARD_MIN_WIDTH = 300.dp
private val WIDE_LAYOUT_MIN_WIDTH = 600.dp
private val LINES_MIN_WIDTH = 320.dp
private val LINES_MAX_WIDTH = 420.dp
private val LINE_SHAPE = RoundedCornerShape(16.dp)
private val GRID_BOTTOM_PADDING = 88.dp

@Composable
fun EcoBrowseScreen(
    onOpeningClick: (String) -> Unit,
    viewModel: EcoBrowseViewModel = viewModel { EcoBrowseViewModel(AppContainer.repository) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.eco_search_title)) },
        floatingActionButton = {
            FloatingActionButton(onClick = { (context as? android.app.Activity)?.finish() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = stringResource(R.string.exit),
                )
            }
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (maxWidth >= WIDE_LAYOUT_MIN_WIDTH) {
                val linesWidth = (maxWidth * 0.36f).coerceIn(LINES_MIN_WIDTH, LINES_MAX_WIDTH)
                Row(Modifier.fillMaxSize()) {
                    EcoLinesPane(
                        state = state,
                        onVolumeSelected = viewModel::onVolumeSelected,
                        onNumberChange = viewModel::onNumberChange,
                        modifier = Modifier
                            .width(linesWidth)
                            .fillMaxHeight(),
                    )
                    VerticalDivider()
                    EcoResultPane(
                        state = state,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    EcoLinesPane(
                        state = state,
                        onVolumeSelected = viewModel::onVolumeSelected,
                        onNumberChange = viewModel::onNumberChange,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider()
                    EcoResultPane(
                        state = state,
                        onOpeningClick = onOpeningClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun EcoLinesPane(
    state: EcoBrowseUiState,
    onVolumeSelected: (EcoVolume) -> Unit,
    onNumberChange: (EcoVolume, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.eco_search_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        EcoVolume.entries.forEach { volume ->
            EcoLine(
                volume = volume,
                number = state.numbers.getValue(volume),
                isActive = volume == state.activeVolume,
                onSelect = { onVolumeSelected(volume) },
                onNumberChange = { onNumberChange(volume, it) },
            )
        }
        SelectedCodeCard(
            code = state.code.code,
            count = state.openings.size,
            color = state.activeVolume.color,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun EcoLine(
    volume: EcoVolume,
    number: Int,
    isActive: Boolean,
    onSelect: () -> Unit,
    onNumberChange: (Int) -> Unit,
) {
    val code = EcoCode(volume, number)
    val lineColor = volume.color
    Surface(
        shape = LINE_SHAPE,
        color = if (isActive) lineColor.copy(alpha = 0.12f) else Color.Transparent,
        border = if (isActive) BorderStroke(1.dp, lineColor) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(LINE_SHAPE)
            .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(lineColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = volume.letter.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = lineColor.onEcoColor,
                )
            }
            Slider(
                value = number.toFloat(),
                onValueChange = { onNumberChange(it.roundToInt()) },
                valueRange = EcoCode.MIN_NUMBER.toFloat()..EcoCode.MAX_NUMBER.toFloat(),
                steps = EcoCode.MAX_NUMBER - EcoCode.MIN_NUMBER - 1,
                colors = ecoSliderColors(lineColor),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
            )
            Text(
                text = code.code,
                style = MaterialTheme.typography.titleMedium,
                color = if (isActive) lineColor.readableOnSurface else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.width(48.dp),
            )
        }
    }
}

@Composable
private fun SelectedCodeCard(code: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.displaySmall,
                color = color.readableOnSurface,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.eco_browse_openings, count),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.eco_browse_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EcoResultPane(
    state: EcoBrowseUiState,
    onOpeningClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.eco_browse_count, state.code.code, state.openings.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(CARD_MIN_WIDTH),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = GRID_BOTTOM_PADDING),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "loading") { EcoLoadingRow() }
            }
            items(items = state.openings, key = { it.id }) { opening ->
                OpeningCard(
                    opening = opening,
                    progress = state.progress[opening.id],
                    onClick = { onOpeningClick(opening.id) },
                )
            }
            if (state.openings.isEmpty() && !state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty") { EcoEmpty(state.code.code) }
            }
        }
    }
}

@Composable
private fun EcoLoadingRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(
            text = stringResource(R.string.loading_openings_json),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EcoEmpty(code: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            text = stringResource(R.string.eco_browse_empty, code),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.eco_browse_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}