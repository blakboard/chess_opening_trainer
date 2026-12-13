package chess.openings.ui.list

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chess.openings.R
import chess.openings.data.Opening
import chess.openings.data.OpeningFamilyNames
import chess.openings.data.OpeningProgress
import chess.openings.ui.components.SideMarker
import chess.openings.ui.components.mistakeCountText
import chess.openings.ui.components.movePreview

private const val PREVIEW_PLIES = 4
private const val NESTED_INDENT_DP = 12

/** Every label the tree needs, in the language the phone is set to. */
class OpeningTreeLabels(private val chinese: Boolean) {
    val mainLine: String = if (chinese) "主线" else "Main line"
    val expand: String = if (chinese) "展开" else "Expand"
    val collapse: String = if (chinese) "收起" else "Collapse"
    val expandAll: String = if (chinese) "全部展开" else "Expand all"
    val collapseAll: String = if (chinese) "收起全部" else "Collapse all"
    val selectorTitle: String = if (chinese) "开局选择" else "Openings"
    val allOpenings: String = if (chinese) "全部开局" else "All openings"

    fun lines(count: Int): String = when {
        chinese -> "$count 条线路"
        count == 1 -> "1 line"
        else -> "$count lines"
    }

    fun practiced(done: Int, total: Int): String =
        if (chinese) "已练 $done/$total" else "$done/$total practiced"

    fun summary(matches: String, total: String): String =
        if (chinese) "显示 $matches / $total 个开局" else "$matches / $total openings"

    fun searchSummary(count: String): String =
        if (chinese) "找到 $count 个开局" else "$count openings found"

    fun rootTitle(root: OpeningRoot): String = when (root) {
        OpeningRoot.E4 -> if (chinese) "王兵开局 (1.e4)" else "King's Pawn Openings (1.e4)"
        OpeningRoot.D4 -> if (chinese) "后兵开局 (1.d4)" else "Queen's Pawn Openings (1.d4)"
        OpeningRoot.C4 -> if (chinese) "英国式开局 (1.c4)" else "English Openings (1.c4)"
        OpeningRoot.NF3 -> if (chinese) "扎克陶特开局 (1.Nf3)" else "Zuckertort Openings (1.Nf3)"
        OpeningRoot.OTHER -> if (chinese) "其他开局" else "Other Openings"
    }

    fun familyTitle(family: String): String = OpeningFamilyNames.display(family, chinese)
}

@Composable
fun OpeningGroupRow(
    row: OpeningTreeRow.Group,
    labels: OpeningTreeLabels,
    selected: Boolean,
    onSelect: () -> Unit,
    onToggle: () -> Unit,
) {
    val group = row.group
    val rotation by animateFloatAsState(
        targetValue = if (row.expanded) 0f else -90f,
        label = "opening-group-chevron",
    )
    val isRoot = group.level == 0
    val container = if (isRoot) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = if (isRoot) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (group.level * NESTED_INDENT_DP).dp),
        shape = RoundedCornerShape(if (isRoot) 18.dp else 14.dp),
        color = container,
        contentColor = content,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onSelect)
                .padding(
                    start = 4.dp,
                    end = 12.dp,
                    top = if (isRoot) 10.dp else 6.dp,
                    bottom = if (isRoot) 10.dp else 6.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = if (row.expanded) labels.collapse else labels.expand,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = rotation },
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = groupTitle(group, labels),
                    style = if (isRoot) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.titleSmall
                    },
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = groupSubtitle(row, labels),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            CountBadge(group.count, content)
        }
    }
}

@Composable
fun AllOpeningsRow(
    count: Int,
    labels: OpeningTreeLabels,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = container,
        contentColor = content,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = labels.allOpenings,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = labels.lines(count),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            CountBadge(count, content)
        }
    }
}

@Composable
fun OpeningTreeLeafRow(
    row: OpeningTreeRow.Item,
    labels: OpeningTreeLabels,
    onClick: () -> Unit,
) {
    val opening = row.opening
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ((row.level - 1).coerceAtLeast(0) * NESTED_INDENT_DP).dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SideMarker(opening.side, Modifier.size(36.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = row.title ?: labels.mainLine,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metaText(opening),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                row.progress?.let { progress ->
                    Text(
                        text = progressText(progress),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            row.progress?.let { AttemptsBadge(it) }
        }
    }
}

private fun groupTitle(group: OpeningGroup, labels: OpeningTreeLabels): String = when {
    group.level == 0 -> labels.rootTitle(group.root)
    group.family != null -> labels.familyTitle(group.family)
    else -> group.hint
}

@Composable
private fun groupSubtitle(row: OpeningTreeRow.Group, labels: OpeningTreeLabels): String {
    val group = row.group
    val parts = buildList {
        if (group.hint.isNotBlank()) add(group.hint)
        add(labels.lines(group.count))
        if (row.practiced > 0) add(labels.practiced(row.practiced, group.count))
    }
    return parts.joinToString(" · ")
}

private fun metaText(opening: Opening): String = buildList {
    opening.eco?.let { add("ECO $it") }
    add(movePreview(opening.displayMoves, PREVIEW_PLIES))
}.joinToString(" · ")

@Composable
private fun progressText(progress: OpeningProgress): String =
    stringResource(R.string.card_practiced, progress.attempts, mistakeCountText(progress.lastMistakes))

@Composable
private fun AttemptsBadge(progress: OpeningProgress) {
    val perfect = progress.bestMistakes == 0
    Surface(
        shape = CircleShape,
        color = if (perfect) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        contentColor = if (perfect) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (perfect) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text("${progress.attempts}×", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CountBadge(count: Int, contentColor: Color) {
    Surface(
        shape = CircleShape,
        color = contentColor.copy(alpha = 0.12f),
        contentColor = contentColor,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
        )
    }
}