package chess.openings.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OpeningJsonLocalizationTest {

    private val json = """
        [
          {
            "id": "translated",
            "name": "Italian Game",
            "name_cn": "意大利开局",
            "kind": "family",
            "kind_cn": "体系",
            "style": "Positional",
            "style_cn": "阵地",
            "side": "white",
            "moves": "1.e4 e5 2.Nf3 Nc6 3.Bc4",
            "popularity": 5,
            "tags": ["classical", "open"],
            "tags_cn": ["古典", "开放"],
            "description": "An old opening.",
            "description_cn": "一门古老的开局。",
            "white_ideas": "Develop quickly.",
            "white_ideas_cn": "快速出子。",
            "traps": ["A trap."],
            "traps_cn": ["一个陷阱。"],
            "history": "Played for centuries.",
            "history_cn": "流传了数百年。",
            "sidelines": [
              { "name": "Italian Game: Two Knights", "name_cn": "意大利开局：双马防御", "moves": "1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6", "ply": 5 }
            ]
          },
          {
            "id": "untranslated",
            "name": "Ruy Lopez",
            "kind": "family",
            "side": "white",
            "moves": "1.e4 e5 2.Nf3 Nc6 3.Bb5",
            "description": "The Spanish Game."
          }
        ]
    """.trimIndent()

    private fun only(id: String, chinese: Boolean): Opening {
        val opening = OpeningJsonCatalog.parse(json, chinese = chinese).first { it.id == id }
        return opening
    }

    @Test
    fun englishIsUsedWhenTheSystemIsNotChinese() {
        val opening = only("translated", chinese = false)

        assertEquals("Italian Game", opening.name)
        assertEquals("An old opening.", opening.description)
        assertEquals("Positional", opening.style)
        assertEquals(listOf("classical", "open"), opening.tags)
        assertEquals("Italian Game: Two Knights", opening.sidelines.single().name)
        assertEquals(listOf("White's plan", "Traps", "History"), opening.notes.map { it.title })
    }

    @Test
    fun chineseFieldsAreUsedWhenTheSystemIsChinese() {
        val opening = only("translated", chinese = true)

        assertEquals("意大利开局", opening.name)
        assertEquals("一门古老的开局。", opening.description)
        assertEquals("体系", opening.kind)
        assertEquals("阵地", opening.style)
        assertEquals(listOf("古典", "开放"), opening.tags)
        assertEquals("意大利开局：双马防御", opening.sidelines.single().name)
        assertEquals(listOf("白方计划", "陷阱", "历史"), opening.notes.map { it.title })
        assertTrue(opening.notes.first().text.startsWith("快速出子"))
    }

    @Test
    fun entriesWithoutTranslationsFallBackToEnglish() {
        val opening = only("untranslated", chinese = true)

        assertEquals("Ruy Lopez", opening.name)
        assertEquals("The Spanish Game.", opening.description)
        assertEquals("family", opening.kind)
    }

    @Test
    fun bundledAssetParsesInBothLanguages() {
        val json = File("src/main/assets/openings.json").readText()

        val english = OpeningJsonCatalog.parse(json)
        val chinese = OpeningJsonCatalog.parse(json, chinese = true)

        assertTrue(english.size > 1_400)
        assertEquals(english.size, chinese.size)
        assertTrue(english.any { it.name == "Sicilian Defence, Najdorf Variation" })
        assertTrue(chinese.none { it.name == "Sicilian Defence, Najdorf Variation" })
        assertTrue(chinese.all { opening -> opening.tags.none { it.all { char -> char.code < 128 } } })

        val chineseLines = chinese.flatMap { it.sidelines }
        assertTrue(chineseLines.isNotEmpty())
        assertTrue(
            "untranslated sidelines: " + chineseLines.count { line -> line.name.none { it.code > 0x2E80 } },
            chineseLines.all { line -> line.name.any { it.code > 0x2E80 } },
        )

        val najdorf = chinese.first { it.name == "西西里防御：纳伊多夫变例" }
        assertTrue(najdorf.description.startsWith("纳伊多夫是国际象棋最凶悍的一面"))
        assertEquals(listOf("白方计划", "黑方计划", "陷阱", "名家", "历史"), najdorf.notes.map { it.title })
    }
}
