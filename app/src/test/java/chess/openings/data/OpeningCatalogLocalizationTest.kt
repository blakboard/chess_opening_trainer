package chess.openings.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningCatalogLocalizationTest {

    @Test
    fun englishCatalogIsUnchanged() {
        val openings = OpeningCatalog.localized(chinese = false)
        assertEquals(OpeningCatalog.OPENINGS, openings)
        assertEquals("Italian Game", openings.first { it.id == "italian" }.name)
    }

    @Test
    fun everyCuratedOpeningHasChinese() {
        val chinese = OpeningCatalog.localized(chinese = true)
        assertEquals(OpeningCatalog.OPENINGS.size, chinese.size)
        chinese.forEach { opening ->
            assertTrue("${opening.id} name", opening.name.any { it.code > 0x2E80 })
            assertTrue("${opening.id} description", opening.description.any { it.code > 0x2E80 })
        }
    }

    @Test
    fun chineseKeepsIdsAndLinesIntact() {
        val chinese = OpeningCatalog.localized(chinese = true).associateBy { it.id }
        val english = OpeningCatalog.OPENINGS.associateBy { it.id }
        english.forEach { (id, original) ->
            val translated = chinese.getValue(id)
            assertEquals(original.line, translated.line)
            assertEquals(original.side, translated.side)
            assertEquals(original.sidelines.size, translated.sidelines.size)
            translated.sidelines.forEachIndexed { index, line ->
                assertEquals(original.sidelines[index].san, line.san)
            }
        }
    }

    @Test
    fun chineseSidelineNamesAreTranslated() {
        val italian = OpeningCatalog.localized(chinese = true).first { it.id == "italian" }
        assertEquals("3...Nf6 双马防御", italian.sidelines[0].name)
        assertEquals("2...d6 菲利多尔防御", italian.sidelines[1].name)
    }
}