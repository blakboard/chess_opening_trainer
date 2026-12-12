package chess.openings.data

import chess.openings.model.PieceColor

object OpeningCatalog {

    private class Chinese(
        val name: String,
        val description: String,
        val sidelines: Map<String, String> = emptyMap(),
    )

    /** The nine curated openings in Chinese, keyed by id. English stays in [OPENINGS]. */
    private val CHINESE: Map<String, Chinese> = mapOf(
        "italian" to Chinese(
            name = "意大利开局：宁静局",
            description = "宁静局：先出子、易位，再用 c3 与 d3 慢慢搭起阵形。",
            sidelines = mapOf(
                "3...Nf6 Two Knights" to "3...Nf6 双马防御",
                "2...d6 Philidor" to "2...d6 菲利多尔防御",
            ),
        ),
        "ruy-lopez" to Chinese(
            name = "西班牙开局：封闭",
            description = "用 Bb5 压住 e5 的防守者，随后把象退到 b3。",
        ),
        "sicilian-najdorf" to Chinese(
            name = "西西里防御：纳伊多夫",
            description = "黑方对 1.e4 最尖锐的应法；...a6 不让白马进 b5。",
            sidelines = mapOf(
                "2.c3 Alapin" to "2.c3 阿拉平变例",
                "3.Bb5+ Moscow" to "3.Bb5+ 莫斯科变例",
            ),
        ),
        "french-advance" to Chinese(
            name = "法国防御：推进变例",
            description = "白方用 e5 抢空间；黑方以 ...c5、...Nc6、...Qb6 打击 d4 兵。",
        ),
        "caro-kann-classical" to Chinese(
            name = "卡罗-康防御：古典变例",
            description = "黑方结构稳固；光格象赶在 ...e6 之前出来。",
        ),
        "qgd" to Chinese(
            name = "拒后翼弃兵",
            description = "古典主线：用 Bg5 牵住 f6 马，稳稳地出子。",
        ),
        "kings-indian" to Chinese(
            name = "王翼印度防御",
            description = "黑方让白方搭起大中心，再用 ...e5 反击。",
        ),
        "london" to Chinese(
            name = "伦敦体系",
            description = "与其说是一条线路，不如说是一个阵形：Bf4、e3、c3、Nbd2，几乎对什么都适用。",
            sidelines = mapOf(
                "2...c5" to "2...c5",
                "1...Nf6 King's Indian setup" to "1...Nf6 王翼印度阵形",
            ),
        ),
        "english" to Chinese(
            name = "英格兰开局：西西里镜像",
            description = "1.c4 e5 之后，白方等于多走一步的西西里。",
        ),
    )

    val OPENINGS: List<Opening> = listOf(
        Opening(
            id = "italian",
            name = "Italian Game",
            description = "Giuoco Pianissimo: develop, castle, then build slowly with c3 and d3.",
            side = PieceColor.WHITE,
            line = "e4 e5 Nf3 Nc6 Bc4 Bc5 c3 Nf6 d3 d6 O-O O-O",
            sidelines = listOf(
                OpeningLine("3...Nf6 Two Knights", "e4 e5 Nf3 Nc6 Bc4 Nf6 d3 Be7 O-O O-O Re1 d6 c3"),
                OpeningLine("2...d6 Philidor", "e4 e5 Nf3 d6 d4 exd4 Nxd4 Nf6 Nc3 Be7"),
            ),
        ),
        Opening(
            id = "ruy-lopez",
            name = "Ruy Lopez: Closed",
            description = "Pressure on the e5 defender with Bb5, then the retreat to b3.",
            side = PieceColor.WHITE,
            line = "e4 e5 Nf3 Nc6 Bb5 a6 Ba4 Nf6 O-O Be7 Re1 b5 Bb3",
        ),
        Opening(
            id = "sicilian-najdorf",
            name = "Sicilian Defense: Najdorf",
            description = "Black's sharpest answer to 1.e4; ...a6 keeps the knights off b5.",
            side = PieceColor.BLACK,
            line = "e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6",
            sidelines = listOf(
                OpeningLine("2.c3 Alapin", "e4 c5 c3 Nf6 e5 Nd5 d4 cxd4 Nf3 Nc6"),
                OpeningLine("3.Bb5+ Moscow", "e4 c5 Nf3 d6 Bb5+ Bd7 Bxd7+ Qxd7 O-O Nc6 c3 Nf6"),
            ),
        ),
        Opening(
            id = "french-advance",
            name = "French Defense: Advance",
            description = "White grabs space with e5; Black hits the d4 pawn with ...c5, ...Nc6 and ...Qb6.",
            side = PieceColor.BLACK,
            line = "e4 e6 d4 d5 e5 c5 c3 Nc6 Nf3 Qb6",
        ),
        Opening(
            id = "caro-kann-classical",
            name = "Caro-Kann: Classical",
            description = "Solid structure for Black; the light-squared bishop gets out before ...e6.",
            side = PieceColor.BLACK,
            line = "e4 c6 d4 d5 Nc3 dxe4 Nxe4 Bf5 Ng3 Bg6",
        ),
        Opening(
            id = "qgd",
            name = "Queen's Gambit Declined",
            description = "Classical main line: pin the f6 knight with Bg5 and develop calmly.",
            side = PieceColor.WHITE,
            line = "d4 d5 c4 e6 Nc3 Nf6 Bg5 Be7 e3 O-O Nf3",
        ),
        Opening(
            id = "kings-indian",
            name = "King's Indian Defense",
            description = "Black lets White build a big centre, then strikes back with ...e5.",
            side = PieceColor.BLACK,
            line = "d4 Nf6 c4 g6 Nc3 Bg7 e4 d6 Nf3 O-O Be2 e5",
        ),
        Opening(
            id = "london",
            name = "London System",
            description = "A setup more than a line: Bf4, e3, c3 and Nbd2 against almost anything.",
            side = PieceColor.WHITE,
            line = "d4 d5 Bf4 Nf6 e3 e6 Nf3 c5 c3 Nc6 Nbd2 Bd6",
            sidelines = listOf(
                OpeningLine("2...c5", "d4 d5 Bf4 c5 e3 Nc6 c3 Qb6 Qb3 c4 Qc2"),
                OpeningLine("1...Nf6 King's Indian setup", "d4 Nf6 Bf4 g6 e3 Bg7 Nf3 O-O Be2 d6 h3"),
            ),
        ),
        Opening(
            id = "english",
            name = "English Opening: Reversed Sicilian",
            description = "A Sicilian with an extra tempo for White after 1.c4 e5.",
            side = PieceColor.WHITE,
            line = "c4 e5 Nc3 Nf6 g3 d5 cxd5 Nxd5 Bg2 Nb6",
        ),
    )

    /**
     * The curated nine, in Chinese when the system asks for it. Line names are translated
     * too, so practice progress recorded in one language does not match the other.
     */
    fun localized(chinese: Boolean): List<Opening> {
        if (!chinese) return OPENINGS
        return OPENINGS.map { opening ->
            val translated = CHINESE[opening.id] ?: return@map opening
            opening.copy(
                name = translated.name,
                description = translated.description,
                sidelines = opening.sidelines.map { line ->
                    translated.sidelines[line.name]?.let { line.copy(name = it) } ?: line
                },
            )
        }
    }
}
