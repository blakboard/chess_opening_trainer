package chess.openings.ui.list

import chess.openings.data.OpeningCatalog
import chess.openings.model.PieceColor
import org.junit.Assert.assertEquals
import org.junit.Test

class OpeningCriteriaTest {
    private fun matchingIds(criteria: OpeningCriteria): List<String> =
        OpeningCatalog.OPENINGS.filter(criteria::matches).map { it.id }

    @Test
    fun defaultCriteriaKeepsEveryOpening() {
        assertEquals(OpeningCatalog.OPENINGS.size, matchingIds(OpeningCriteria()).size)
    }

    @Test
    fun sideFilterKeepsOnlyOpeningsForThatSide() {
        val expected = OpeningCatalog.OPENINGS.filter { it.side == PieceColor.WHITE }.map { it.id }
        assertEquals(expected, matchingIds(OpeningCriteria(side = SideFilter.WHITE)))
    }

    @Test
    fun firstMoveFilterKeepsOnlyOpeningsStartingWithThatMove() {
        val expected = OpeningCatalog.OPENINGS.filter { it.firstMove == "e2e4" }.map { it.id }
        assertEquals(expected, matchingIds(OpeningCriteria(filter = OpeningFilter.E4)))
    }
}
