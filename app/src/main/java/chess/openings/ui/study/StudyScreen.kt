package chess.openings.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import chess.openings.AppContainer
import chess.openings.R
import chess.openings.data.Opening
import chess.openings.data.OpeningLine
import chess.openings.model.PieceColor
import chess.openings.ui.components.AppTopBar
import chess.openings.ui.components.BoardWithPanel
import chess.openings.ui.components.ChessBoard
import chess.openings.ui.components.InfoPill
import chess.openings.ui.components.MoveList
import chess.openings.ui.components.PillColors
import chess.openings.ui.components.SideBadge
import chess.openings.ui.components.lastMoveHighlights

@Composable
fun StudyScreen(
    onBack: () -> Unit,
    onPractice: (String) -> Unit,
    viewModel: StudyViewModel = viewModel {
        StudyViewModel(createSavedStateHandle(), AppContainer.repository, AppContainer.sounds)
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isMoveListVisible by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        topBar = {
            // 去掉左上角返回箭头：只传标题，不再传 onBack 给 AppTopBar
            AppTopBar(title = state.opening.name, onBack = null)
        }
    ) { padding ->
        BoardWithPanel(
            modifier = Modifier.padding(padding),
            board = { boardModifier ->
                ChessBoard(
                    board = state.position.pieces,
                    modifier = boardModifier,
                    isFlipped = state.opening.side == PieceColor.BLACK,
                    highlights = lastMoveHighlights(state.lastMove),
                )
            },
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onPractice(state.opening.id) },
                        modifier = Modifier.weight(1f),
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Text(
                            stringResource(R.string.practice_this_opening),
                            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing)
                        )
                    }
                    Button(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    ) {
                        Icon(
                            Icons.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Text(
                            stringResource(R.string.exit),
                            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing)
                        )
                    }
                }
            },
        ) {
            NavigationButtons(state = state, viewModel = viewModel)
            if (state.opening.lines.size > 1) {
                LinePicker(lines = state.opening.lines, selectedIndex = state.lineIndex, onSelect = viewModel::selectLine)
            }
            MovesHeader(isExpanded = isMoveListVisible, onToggle = { isMoveListVisible = !isMoveListVisible })
            if (isMoveListVisible) {
                MoveList(
                    moves = state.line.displayMoves,
                    highlightedIndex = state.moveIndex - 1,
                    onMoveClick = { index -> viewModel.goTo(index + 1) },
                )
            }
            OpeningSummary(state.opening)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpeningSummary(opening: Opening) {
    val uriHandler = LocalUriHandler.current
    val ctx = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SideBadge(opening.side)
                opening.eco?.let { eco ->
                    InfoPill(
                        text = stringResource(R.string.eco, eco),
                        colors = PillColors(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.colorScheme.onSurface
                        ),
                    )
                }
                opening.popularity?.let { popularity ->
                    InfoPill(
                        text = stringResource(R.string.popularity, popularity),
                        colors = PillColors(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.colorScheme.onSurface
                        ),
                    )
                }
                opening.difficulty?.let { difficulty ->
                    InfoPill(
                        text = stringResource(R.string.difficulty, difficulty),
                        colors = PillColors(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.colorScheme.onSurface
                        ),
                    )
                }
            }
            val tags = (listOfNotNull(opening.kind, opening.style) + opening.tags).joinToString(" · ")
            if (tags.isNotEmpty()) {
                Text(
                    tags,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (opening.description.isNotEmpty()) {
                Text(opening.description, style = MaterialTheme.typography.bodyMedium)
            }
            opening.notes.forEach { note ->
                Text(
                    note.title,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    note.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            opening.url?.let { url ->
                TextButton(onClick = { runCatching { uriHandler.openUri(url) } }) {
                    Text(stringResource(R.string.open_source_page))
                }
            }
        }
    }
}

@Composable
private fun NavigationButtons(state: StudyUiState, viewModel: StudyViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(
            painterResource(R.drawable.ic_first_move),
            stringResource(R.string.first_move),
            state.canGoBack,
            viewModel::goToStart
        )
        StepButton(
            rememberVectorPainter(Icons.AutoMirrored.Filled.KeyboardArrowLeft),
            stringResource(R.string.previous_move),
            state.canGoBack,
            viewModel::goBack
        )
        Text(
            stringResource(R.string.move_counter, state.moveIndex, state.line.moves.size),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        StepButton(
            rememberVectorPainter(Icons.AutoMirrored.Filled.KeyboardArrowRight),
            stringResource(R.string.next_move),
            state.canGoForward,
            viewModel::goForward
        )
        StepButton(
            painterResource(R.drawable.ic_last_move),
            stringResource(R.string.last_move),
            state.canGoForward,
            viewModel::goToEnd
        )
    }
}

@Composable
private fun StepButton(icon: Painter, description: String, isEnabled: Boolean, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, enabled = isEnabled) {
        Icon(icon, contentDescription = description)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinePicker(lines: List<OpeningLine>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        lines.forEachIndexed { index, line ->
            FilterChip(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                label = { Text(line.name) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun MovesHeader(isExpanded: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.moves),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onToggle) {
            Text(if (isExpanded) stringResource(R.string.hide) else stringResource(R.string.show))
            Icon(
                if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
        }
    }
}
