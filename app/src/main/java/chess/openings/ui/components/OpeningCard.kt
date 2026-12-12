package chess.openings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chess.openings.R
import chess.openings.data.Opening
import chess.openings.data.OpeningProgress

private const val PREVIEW_PLY_COUNT = 6

@Composable
fun mistakeCountText(mistakes: Int): String =
    if (mistakes == 1) {
        stringResource(R.string.card_mistake_singular)
    } else {
        stringResource(R.string.card_mistake_plural, mistakes)
    }

@Composable
fun OpeningCard(
    opening: Opening,
    progress: OpeningProgress?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SideMarker(opening.side)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    opening.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    sideAndLinesText(opening),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                opening.meta?.let { meta ->
                    Text(
                        meta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                opening.rating?.let { rating ->
                    Text(
                        rating,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    movePreview(opening.displayMoves, PREVIEW_PLY_COUNT) + " …",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ProgressRow(progress, Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun ProgressRow(progress: OpeningProgress?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (progress == null) {
            InfoPill(
                text = stringResource(R.string.card_not_practiced),
                colors = PillColors(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurfaceVariant),
            )
        } else {
            BestResultPill(progress.bestMistakes)
            Text(
                stringResource(R.string.card_practiced, progress.attempts, mistakeCountText(progress.lastMistakes)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BestResultPill(bestMistakes: Int) {
    if (bestMistakes == 0) {
        InfoPill(
            text = stringResource(R.string.card_best_no_mistakes),
            colors = PillColors(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer),
            icon = Icons.Filled.Star,
        )
    } else {
        InfoPill(
            text = stringResource(R.string.card_best_mistakes, mistakeCountText(bestMistakes)),
            colors = PillColors(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer),
        )
    }
}

@Composable
private fun sideAndLinesText(opening: Opening): String {
    val sideText = opening.side.displayName()
    return if (opening.lines.size == 1) {
        stringResource(R.string.card_lines_single, sideText)
    } else {
        stringResource(R.string.card_lines_plural, sideText, opening.lines.size)
    }
}
