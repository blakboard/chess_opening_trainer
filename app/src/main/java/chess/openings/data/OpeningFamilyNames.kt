package chess.openings.data

import java.util.Locale

/**
 * openings.json names are written as "Family: Variation" or "Family, Variation",
 * with a fair amount of duplication in the family part ("Sicilian Defence" vs
 * "Sicilian", "QGD" vs "Queen's Gambit Declined"). This object folds those
 * spellings onto one canonical English family name so the opening tree does not
 * show the same family twice, and translates the family names that have a
 * settled Chinese name.
 */
object OpeningFamilyNames {

    private val SEPARATORS = charArrayOf(':', '：', ',', '，')

    private val ALIASES: List<Pair<String, String>> = listOf(
        "sicilian" to "Sicilian Defence",
        "ruy" to "Ruy Lopez",
        "queen's gambit declined" to "Queen's Gambit Declined",
        "qgd" to "Queen's Gambit Declined",
        "queen's gambit accepted" to "Queen's Gambit Accepted",
        "qga" to "Queen's Gambit Accepted",
        "queen's gambit" to "Queen's Gambit",
        "king's indian attack" to "King's Indian Attack",
        "king's indian" to "King's Indian Defence",
        "nimzo-indian" to "Nimzo-Indian Defence",
        "queen's indian" to "Queen's Indian Defence",
        "bogo-indian" to "Bogo-Indian Defence",
        "old indian" to "Old Indian Defence",
        "french" to "French Defence",
        "english" to "English Opening",
        "neo-grünfeld" to "Neo-Grünfeld",
        "neo-grunfeld" to "Neo-Grünfeld",
        "grünfeld" to "Grünfeld Defence",
        "grunfeld" to "Grünfeld Defence",
        "caro-kann" to "Caro-Kann Defence",
        "semi-slav" to "Semi-Slav Defence",
        "slav" to "Slav Defence",
        "dutch" to "Dutch Defence",
        "modern benoni" to "Benoni",
        "old benoni" to "Benoni",
        "benoni" to "Benoni",
        "benko" to "Benko Gambit",
        "catalan" to "Catalan Opening",
        "vienna" to "Vienna Game",
        "pirc" to "Pirc Defence",
        "two knights" to "Two Knights Defence",
        "four knights" to "Four Knights Game",
        "king's gambit" to "King's Gambit",
        "kga" to "King's Gambit",
        "scotch" to "Scotch Game",
        "italian" to "Italian Game",
        "london" to "London System",
        "réti" to "Réti Opening",
        "reti" to "Réti Opening",
        "alekhine" to "Alekhine's Defence",
        "scandinavian" to "Scandinavian Defence",
        "modern defence" to "Modern Defence",
        "modern defense" to "Modern Defence",
        "trompowsky" to "Trompowsky Attack",
        "bishop's opening" to "Bishop's Opening",
        "petrov" to "Petrov's Defence",
        "petroff" to "Petrov's Defence",
        "budapest" to "Budapest Gambit",
        "bird's" to "Bird's Opening",
        "colle" to "Colle System",
        "philidor" to "Philidor Defence",
        "ponziani" to "Ponziani Opening",
        "torre" to "Torre Attack",
        "smith-morra" to "Smith-Morra Gambit",
        "blackmar-diemer" to "Blackmar-Diemer Gambit",
        "blumenfeld" to "Blumenfeld Counter-Gambit",
        "englund" to "Englund Gambit",
        "nimzowitsch-larsen" to "Nimzowitsch-Larsen Attack",
        "polish" to "Polish (Sokolsky) Opening",
        "grob" to "Grob's Attack",
        "richter-veresov" to "Richter-Veresov Attack",
        "king's knight" to "King's Knight Opening",
        "king's pawn" to "King's Pawn Game",
        "queen's pawn" to "Queen's Pawn Game",
        "centre game" to "Centre Game",
        "center game" to "Centre Game",
        "uncommon" to "Uncommon Opening",
    )

    private val CHINESE: Map<String, String> = mapOf(
        "Sicilian Defence" to "西西里防御",
        "Ruy Lopez" to "西班牙开局",
        "Queen's Gambit Declined" to "拒后翼弃兵",
        "Queen's Gambit Accepted" to "接受后翼弃兵",
        "Queen's Gambit" to "后翼弃兵",
        "King's Indian Attack" to "王翼印度进攻",
        "King's Indian Defence" to "王翼印度防御",
        "Nimzo-Indian Defence" to "尼姆佐-印度防御",
        "Queen's Indian Defence" to "后翼印度防御",
        "Bogo-Indian Defence" to "博戈-印度防御",
        "Old Indian Defence" to "古印度防御",
        "Indian Defence Deep Lines" to "印度防御深度线路",
        "French Defence" to "法国防御",
        "English Opening" to "英格兰开局",
        "Grünfeld Defence" to "格林菲尔德防御",
        "Neo-Grünfeld" to "新格林菲尔德",
        "Caro-Kann Defence" to "卡罗-康防御",
        "Semi-Slav Defence" to "半斯拉夫防御",
        "Slav Defence" to "斯拉夫防御",
        "Dutch Defence" to "荷兰防御",
        "Benoni" to "贝诺尼",
        "Benko Gambit" to "本科弃兵",
        "Catalan Opening" to "加泰罗尼亚开局",
        "Vienna Game" to "维也纳开局",
        "Pirc Defence" to "皮尔茨防御",
        "Two Knights Defence" to "双马防御",
        "Four Knights Game" to "四马开局",
        "King's Gambit" to "王翼弃兵",
        "Scotch Game" to "苏格兰开局",
        "Italian Game" to "意大利开局",
        "London System" to "伦敦体系",
        "Réti Opening" to "列蒂开局",
        "Alekhine's Defence" to "阿廖欣防御",
        "Scandinavian Defence" to "斯堪的纳维亚防御",
        "Modern Defence" to "现代防御",
        "Trompowsky Attack" to "特罗姆波夫斯基进攻",
        "Bishop's Opening" to "象开局",
        "Petrov's Defence" to "彼得罗夫防御",
        "Budapest Gambit" to "布达佩斯弃兵",
        "Bird's Opening" to "伯德开局",
        "Colle System" to "科莱体系",
        "Philidor Defence" to "菲利多尔防御",
        "Ponziani Opening" to "庞齐亚尼开局",
        "Torre Attack" to "托雷进攻",
        "Smith-Morra Gambit" to "史密斯-莫拉弃兵",
        "Blackmar-Diemer Gambit" to "布莱克马尔-迪默弃兵",
        "Blumenfeld Counter-Gambit" to "布卢门菲尔德反弃兵",
        "Englund Gambit" to "英格兰德弃兵",
        "Nimzowitsch-Larsen Attack" to "尼姆佐维奇-拉森进攻",
        "Polish (Sokolsky) Opening" to "波兰开局",
        "Grob's Attack" to "格罗布进攻",
        "Richter-Veresov Attack" to "里希特-韦列索夫进攻",
        "King's Knight Opening" to "王马开局",
        "King's Pawn Game" to "王兵对局",
        "Queen's Pawn Game" to "后兵对局",
        "Centre Game" to "中心开局",
        "Uncommon Opening" to "少见开局",
        "Semi-Open Deep Lines" to "半开放深度线路",
        "Open Game Deep Lines" to "开放局面深度线路",
        "Closed Game Deep Lines" to "封闭局面深度线路",
        "Classical Game Deep Lines" to "古典局面深度线路",
        "Flank Opening Deep Lines" to "侧翼开局深度线路",
        "Open Game Gambits" to "开放局面弃兵",
        "Rare King's Pawn Defences" to "少见王兵防御",
        "Queen's Pawn Counter-Gambits" to "后兵反弃兵",
        "Open Sicilian Systems" to "开放西西里体系",
        "Flank Opening Systems" to "侧翼开局体系",
    )

    private val EXTRA_CHINESE_ALIASES: Map<String, String> = mapOf(
        "王翼印度" to "King's Indian Defence",
        "后兵开局" to "Queen's Pawn Game",
        "王兵开局" to "King's Pawn Game",
        "王兵对局" to "King's Pawn Game",
        "王马开局" to "King's Knight Opening",
        "印度防御体系" to "Indian Defence Deep Lines",
        "古典开局深度线路" to "Classical Game Deep Lines",
    )

    private val CHINESE_ALIASES: Map<String, String> = buildMap {
        CHINESE.forEach { (english, chinese) -> put(chinese, english) }
        putAll(EXTRA_CHINESE_ALIASES)
    }

    /** "Sicilian Defence: Najdorf Variation" -> "Sicilian Defence". */
    fun familyOf(name: String): String {
        val trimmed = name.trim()
        val cut = trimmed.indexOfFirst { it in SEPARATORS }
        return if (cut > 0) trimmed.substring(0, cut).trim() else trimmed
    }

    /** "Sicilian Defence: Najdorf Variation" -> "Najdorf Variation"; null for a family's own line. */
    fun variationOf(name: String): String? {
        val trimmed = name.trim()
        val cut = trimmed.indexOfFirst { it in SEPARATORS }
        if (cut < 0) return null
        return trimmed.substring(cut + 1).trim().takeIf { it.isNotEmpty() }
    }

    fun canonical(family: String): String {
        val trimmed = family.trim()
        if (trimmed.isEmpty()) return trimmed
        CHINESE_ALIASES[trimmed]?.let { return it }
        val lower = trimmed.lowercase(Locale.ROOT)
        return ALIASES.firstOrNull { lower.startsWith(it.first) }?.second ?: trimmed
    }

    fun display(canonical: String, chinese: Boolean): String =
        if (chinese) CHINESE[canonical] ?: canonical else canonical
}