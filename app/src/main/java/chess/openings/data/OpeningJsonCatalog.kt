package chess.openings.data

import android.content.Context
import chess.openings.model.PieceColor
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Loads the openings bundled in `assets/openings.json`.
 *
 * Each entry looks like
 * ```
 * { "id": "italian-game-c50", "name": "...", "kind": "family", "eco": "A10",
 *   "moves": "1.c4 Nf6 2.Nc3 ...", "side": "white", "style": "Positional",
 *   "tags": [...], "description": "...",
 *   "sidelines": [
 *     { "name": "Italian Game: Two Knights Defence",
 *       "moves": "1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6 ...", "ply": 5, "eco": "C55" }
 *   ], ... }
 * ```
 *
 * Two normalisations happen before the data reaches [Opening] / [OpeningLine]:
 *  - `moves` loses its move numbers ("1.c4 Nf6" -> "c4 Nf6"), because [OpeningLine]
 *    parses plain SAN with chesslib.
 *  - `sidelines` is flattened into `List<OpeningLine>`, de-duplicated by name and
 *    ordered by the branch point `ply` (deepest first) so the UI shows lines that
 *    stay closest to the main move first.
 */
object OpeningJsonCatalog {

    const val ASSET_FILE = "openings.json"

    private val WHITESPACE = Regex("\\s+")
    private val MOVE_NUMBER = Regex("^\\d+\\.+")
    private val ANNOTATION = Regex("[!?]+$")
    private const val ELLIPSIS = "..."

    @Volatile
    private var cached: List<Opening>? = null
    private val cacheLock = Any()

    /**
     * Reads and parses the asset once per process. Never throws: a broken file
     * simply yields an empty list.
     */
    fun load(context: Context): List<Opening> {
        cached?.let { return it }
        return synchronized(cacheLock) {
            cached ?: parseAsset(context.applicationContext).also { cached = it }
        }
    }

    /** Drops the cached list; call it after replacing the asset during development. */
    fun invalidate() {
        synchronized(cacheLock) { cached = null }
    }

    private fun parseAsset(context: Context): List<Opening> {
        val json = runCatching {
            context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()
        val reservedIds = OpeningCatalog.OPENINGS.mapTo(HashSet()) { it.id }
        return parse(json, reservedIds)
    }

    /**
     * Parses the JSON payload. Entries whose line is unusable are skipped.
     *
     * @param maxLinePly when set, every line (main line and sidelines) is cut to at
     *   most this many half-moves. Keeps the list readable next to your curated
     *   short repertoire lines; leave it at [Int.MAX_VALUE] to keep the full theory.
     */
    fun parse(
        json: String,
        reservedIds: Set<String> = emptySet(),
        maxLinePly: Int = Int.MAX_VALUE,
    ): List<Opening> {
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val usedIds = HashSet<String>(reservedIds)
        val openings = ArrayList<Opening>(array.length())
        for (index in 0 until array.length()) {
            val entry = array.optJSONObject(index) ?: continue
            val opening = entry.toOpening(usedIds, maxLinePly) ?: continue
            openings += opening
        }
        return openings
    }

    /** "1.c4 Nf6 2.Nc3 e5" -> "c4 Nf6 Nc3 e5". */
    fun normalizedMoves(raw: String): String = raw.split(WHITESPACE)
        .mapNotNull { token ->
            val san = ANNOTATION.replace(MOVE_NUMBER.replace(token, ""), "").trim()
            san.takeIf { it.isNotEmpty() && it != ELLIPSIS }
        }
        .joinToString(" ")

    private fun cutToPly(san: String, maxPly: Int): String {
        if (maxPly == Int.MAX_VALUE) return san
        if (maxPly <= 0) return ""
        val tokens = san.split(' ')
        return if (tokens.size <= maxPly) san else tokens.take(maxPly).joinToString(" ")
    }

    private fun JSONObject.toOpening(usedIds: MutableSet<String>, maxPly: Int): Opening? {
        val name = optString("name").trim()
        if (name.isEmpty()) return null
        val eco = optString("eco").trim()
        val san = cutToPly(normalizedMoves(optString("moves")), maxPly)
        if (san.isEmpty()) return null

        return runCatching {
            Opening(
                id = resolveId(usedIds, name, eco, optId),
                name = name,
                description = optString("description").trim(),
                side = side(optString("side")),
                line = san,
                sidelines = sidelines(maxPly),
                eco = eco.ifBlank { null },
                style = optString("style").trim().ifBlank { null },
                kind = optString("kind").trim().ifBlank { null },
                tags = stringList("tags"),
                notes = notes(),
                origin = OpeningOrigin.JSON,
                popularity = optInt("popularity", 0).takeIf { it > 0 },
                difficulty = optInt("difficulty", 0).takeIf { it > 0 },
                url = optString("url").trim().ifBlank { null },
            )
        }.getOrNull()
    }

    /** Reads `sidelines`, drops broken/duplicate entries and orders by `ply`. */
    private fun JSONObject.sidelines(maxPly: Int): List<OpeningLine> {
        val array = optJSONArray("sidelines") ?: return emptyList()
        if (array.length() == 0) return emptyList()

        val parsed = ArrayList<Triple<Int, Int, OpeningLine>>(array.length())
        for (index in 0 until array.length()) {
            val obj = array.optJSONObject(index) ?: continue
            val name = obj.optString("name").trim()
            if (name.isEmpty()) continue
            val san = cutToPly(normalizedMoves(obj.optString("moves")), maxPly)
            if (san.isEmpty()) continue
            // ply === 0 means "differs from the very first move": keep it, just sort last.
            val ply = obj.optInt("ply", 0).coerceAtLeast(0)
            parsed += Triple(ply, index, OpeningLine(name, san))
        }

        return parsed
            .distinctBy { it.third.name }
            .sortedWith(compareByDescending<Triple<Int, Int, OpeningLine>> { it.first }.thenBy { it.second })
            .map { it.third }
    }

    private fun JSONObject.notes(): List<OpeningNote> = buildList {
        note("White's plan", optString("white_ideas"))?.let { add(it) }
        note("Black's plan", optString("black_ideas"))?.let { add(it) }
        val traps = stringList("traps")
        if (traps.isNotEmpty()) add(OpeningNote("Traps", traps.joinToString("\n") { "• $it" }))
        val players = stringList("famous_players")
        if (players.isNotEmpty()) add(OpeningNote("Famous players", players.joinToString(", ")))
        note("History", optString("history"))?.let { add(it) }
    }

    private fun note(title: String, text: String): OpeningNote? =
        text.trim().takeIf { it.isNotEmpty() }?.let { OpeningNote(title, it) }

    private fun JSONObject.stringList(key: String): List<String> {
        val array = optJSONArray(key) ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            array.optString(index).trim().takeIf { it.isNotEmpty() }
        }
    }

    /**
     * `side` in the data is `white`, `black` or (for a handful of junk lines such as
     * 1.a3) `either`. [PieceColor] only has two values, so `either` falls back to
     * White; special-case it in the UI if you ever show a "for Black" filter.
     */
    private fun side(raw: String): PieceColor =
        if (raw.trim().equals("black", ignoreCase = true)) PieceColor.BLACK else PieceColor.WHITE

    /** Prefers the stable `id` shipped in the JSON, falling back to a slug. */
    private fun resolveId(
        usedIds: MutableSet<String>,
        name: String,
        eco: String,
        shipped: String,
    ): String {
        if (shipped.isNotEmpty() && usedIds.add(shipped)) return shipped
        return uniqueId(name, eco, usedIds)
    }

    private val JSONObject.optId: String
        get() = optString("id").trim()

    private fun uniqueId(name: String, eco: String, usedIds: MutableSet<String>): String {
        val base = buildString {
            append(slug(name))
            val ecoSlug = slug(eco)
            if (ecoSlug.isNotEmpty()) append('-').append(ecoSlug)
        }.ifEmpty { "opening" }

        var candidate = base
        var suffix = 2
        while (!usedIds.add(candidate)) {
            candidate = "$base-$suffix"
            suffix++
        }
        return candidate
    }

    private fun slug(text: String): String {
        val builder = StringBuilder(text.length)
        for (char in text.lowercase(Locale.US)) {
            when {
                char in 'a'..'z' || char in '0'..'9' -> builder.append(char)
                builder.isNotEmpty() && builder.last() != '-' -> builder.append('-')
            }
        }
        return builder.toString().trim('-')
    }
}
//（注：内容由AI生成）
