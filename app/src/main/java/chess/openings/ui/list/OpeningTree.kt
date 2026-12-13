package chess.openings.ui.list

import chess.openings.data.Opening
import chess.openings.data.OpeningFamilyNames
import chess.openings.data.OpeningProgress

/** The five groups the opening selector starts with. */
enum class OpeningRoot(val id: String) {
    E4("e4"),
    D4("d4"),
    C4("c4"),
    NF3("nf3"),
    OTHER("other");

    companion object {
        fun of(firstMove: String): OpeningRoot = when (firstMove) {
            "e2e4" -> E4
            "d2d4" -> D4
            "c2c4" -> C4
            "g1f3" -> NF3
            else -> OTHER
        }
    }
}

/**
 * One node of the opening selector. The root nodes (level 0) are the first move,
 * the children (level 1) are opening families, and an opening with no sibling in
 * its family is folded into the parent as a leaf instead of a one-item folder.
 */
data class OpeningGroup(
    val id: String,
    val root: OpeningRoot,
    val family: String?,
    val hint: String,
    val level: Int,
    val openings: List<Opening> = emptyList(),
    val children: List<OpeningGroup> = emptyList(),
) {
    val count: Int = openings.size + children.sumOf { it.count }
}

/** A row of the flattened tree: either a collapsible group or one opening. */
sealed interface OpeningTreeRow {
    val key: String

    data class Group(
        val group: OpeningGroup,
        val expanded: Boolean,
        val practiced: Int,
    ) : OpeningTreeRow {
        override val key: String get() = "group:${group.id}"
    }

    data class Item(
        val opening: Opening,
        val title: String?,
        val level: Int,
        val progress: OpeningProgress?,
    ) : OpeningTreeRow {
        override val key: String get() = "opening:${opening.id}"
    }
}

object OpeningTree {

    private const val SAMPLE_PLIES = 6

    val rootIds: Set<String> = OpeningRoot.entries.map { "root/${it.id}" }.toSet()

    fun build(openings: List<Opening>): List<OpeningGroup> =
        OpeningRoot.entries.mapNotNull { root ->
            val inRoot = openings.filter { OpeningRoot.of(it.firstMove) == root }
            if (inRoot.isEmpty()) null else buildRoot(root, inRoot)
        }

    private fun buildRoot(root: OpeningRoot, openings: List<Opening>): OpeningGroup {
        val families = openings
            .groupBy { OpeningFamilyNames.canonical(OpeningFamilyNames.familyOf(it.name)) }
            .toList()
            .sortedWith(
                compareByDescending<Pair<String, List<Opening>>> { it.second.size }
                    .thenBy { it.first.lowercase() }
            )

        val children = ArrayList<OpeningGroup>(families.size)
        val singles = ArrayList<Opening>()
        for ((family, members) in families) {
            if (members.size == 1) {
                singles += members.first()
            } else {
                val sorted = sortFamily(members)
                children += OpeningGroup(
                    id = "${root.id}/$family",
                    root = root,
                    family = family,
                    hint = sampleLine(sorted.first()),
                    level = 1,
                    openings = sorted,
                )
            }
        }

        return OpeningGroup(
            id = "root/${root.id}",
            root = root,
            family = null,
            hint = rootHint(root),
            level = 0,
            openings = singles.sortedWith(
                compareByDescending<Opening> { it.popularity ?: 0 }.thenBy { it.name.lowercase() }
            ),
            children = children,
        )
    }

    private fun sortFamily(members: List<Opening>): List<Opening> = members
        .distinctBy { it.name.lowercase() to it.line }
        .sortedWith(
            compareBy<Opening> { if (OpeningFamilyNames.variationOf(it.name) == null) 0 else 1 }
                .thenByDescending { it.popularity ?: 0 }
                .thenBy { it.name.lowercase() }
        )

    private fun rootHint(root: OpeningRoot): String = when (root) {
        OpeningRoot.E4 -> "1.e4"
        OpeningRoot.D4 -> "1.d4"
        OpeningRoot.C4 -> "1.c4"
        OpeningRoot.NF3 -> "1.Nf3"
        OpeningRoot.OTHER -> "1.f4 · 1.b3 · 1.g4"
    }

    private fun sampleLine(opening: Opening): String =
        opening.displayMoves.take(SAMPLE_PLIES).mapIndexed { index, move ->
            if (index % 2 == 0) "${index / 2 + 1}.$move" else move
        }.joinToString(" ")
}

/**
 * Depth-first walk of the tree in display order. Collapsed groups contribute a
 * single row, expanded ones contribute their children first and then their own
 * openings, which keeps the family's main line above its variations.
 */
fun List<OpeningGroup>.flattenRows(
    expanded: Set<String>,
    progress: Map<String, OpeningProgress>,
): List<OpeningTreeRow> {
    val rows = ArrayList<OpeningTreeRow>(512)
    fun append(group: OpeningGroup) {
        val isExpanded = group.id in expanded
        rows += OpeningTreeRow.Group(group, isExpanded, group.practicedCount(progress))
        if (!isExpanded) return
        group.children.forEach { append(it) }
        var mainLineSeen = false
        val titles = HashSet<String>()
        group.openings.forEach { opening ->
            val base = if (group.family == null) opening.name else OpeningFamilyNames.variationOf(opening.name)
            val title = when {
                base == null && !mainLineSeen -> {
                    mainLineSeen = true
                    null
                }

                base == null -> opening.eco?.let { "ECO $it" } ?: opening.name

                titles.add(base.lowercase()) -> base

                else -> opening.eco?.let { "$base · $it" } ?: base
            }
            rows += OpeningTreeRow.Item(
                opening = opening,
                title = title,
                level = group.level + 1,
                progress = progress[opening.id],
            )
        }
    }
    forEach { append(it) }
    return rows
}

private fun OpeningGroup.practicedCount(progress: Map<String, OpeningProgress>): Int =
    openings.count { progress.containsKey(it.id) } + children.sumOf { it.practicedCount(progress) }

fun List<OpeningGroup>.findGroup(id: String): OpeningGroup? {
    for (group in this) {
        if (group.id == id) return group
        group.children.findGroup(id)?.let { return it }
    }
    return null
}

fun OpeningGroup.openingsDeep(): List<Opening> = buildList {
    addAll(openings)
    children.forEach { addAll(it.openingsDeep()) }
}