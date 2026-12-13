package chess.openings.ui.list

import chess.openings.data.Opening
import chess.openings.data.OpeningCatalog
import chess.openings.model.PieceColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningTreeTest {

    private val catalog = OpeningCatalog.OPENINGS
    private val groups = OpeningTree.build(catalog)

    @Test
    fun collapsedTreeKeepsOnlyTheFirstMoveGroups() {
        val rows = groups.flattenRows(expanded = emptySet(), progress = emptyMap())
        assertEquals(groups.size, rows.size)
        assertTrue(rows.all { it is OpeningTreeRow.Group && !it.expanded })
    }

    @Test
    fun firstMovesBecomeTheRoots() {
        assertEquals(listOf(OpeningRoot.E4, OpeningRoot.D4, OpeningRoot.C4), groups.map { it.root })
        assertEquals(catalog.count { it.firstMove == "e2e4" }, groups.first().count)
    }

    @Test
    fun anOnlyChildHangsUnderItsFirstMoveInsteadOfInAFolder() {
        val e4 = groups.first { it.root == OpeningRoot.E4 }
        assertTrue(e4.children.isEmpty())
        assertEquals(catalog.count { it.firstMove == "e2e4" }, e4.openings.size)
    }

    @Test
    fun expandingEverythingListsEveryOpeningOnce() {
        val open = HashSet<String>()
        fun collect(group: OpeningGroup) {
            open += group.id
            group.children.forEach { collect(it) }
        }
        groups.forEach { collect(it) }

        val rows = groups.flattenRows(expanded = open, progress = emptyMap())
        val listed = rows.filterIsInstance<OpeningTreeRow.Item>().map { it.opening.id }

        assertEquals(catalog.size, listed.size)
        assertEquals(catalog.map { it.id }.toSet(), listed.toSet())
        assertEquals("group:root/e4", rows.first().key)
    }

    @Test
    fun variationsLoseTheirFamilyPrefixAndTheMainLineKeepsNone() {
        val family = listOf(
            Opening("main", "Sicilian Defence", "", PieceColor.BLACK, "e4 c5"),
            Opening("najdorf", "Sicilian Defence: Najdorf Variation", "", PieceColor.BLACK, "e4 c5 Nf3 d6"),
        )
        val tree = OpeningTree.build(family)
        assertTrue(tree.first().children.isNotEmpty())

        val open = tree.first().children.first().id
        val rows = tree.flattenRows(expanded = setOf("root/e4", open), progress = emptyMap())
        val items = rows.filterIsInstance<OpeningTreeRow.Item>()

        assertEquals(2, items.size)
        assertEquals(null, items[0].title)
        assertEquals("Najdorf Variation", items[1].title)
    }
}