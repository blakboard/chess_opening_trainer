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
 * { "name": "...", "kind": "family", "eco": "A10", "moves": "1.c4 Nf6 2.Nc3 ...",
 *   "side": "white", "style": "Positional", "tags": [...], "description": "...",
 *   "white_ideas": "...", "black_ideas": "...", "traps": [...],
 *   "famous_players": [...], "history": "..." }
 * ```
 * The `moves` field uses full notation with move numbers ("1.c4 Nf6 2.Nc3"), so it is
 * normalised to plain SAN before it reaches [OpeningLine], which parses it with chesslib.
 */
object OpeningJsonCatalog {
    const val ASSET_FILE = "openings.json"

    private val WHITESPACE = Regex("\\s+")
    private val MOVE_NUMBER = Regex("^\\d+\\.+")
    private val ANNOTATION = Regex("[!?]+$")
    private const val ELLIPSIS = "..."

    /** Reads and parses the asset. Never throws: a broken file simply yields an empty list. */
    fun load(context: Context): List<Opening> {
        val json = runCatching {
            context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()
        val reservedIds = OpeningCatalog.OPENINGS.mapTo(HashSet()) { it.id }
        return parse(json, reservedIds)
    }

    /** Parses the JSON payload. Entries whose line is unusable are skipped. */
    fun parse(json: String, reservedIds: Set<String> = emptySet()): List<Opening> {
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val usedIds = HashSet<String>(reservedIds)
        val openings = ArrayList<Opening>(array.length())
        for (index in 0 until array.length()) {
            val entry = array.optJSONObject(index) ?: continue
            val opening = entry.toOpening(usedIds) ?: continue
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

    private fun JSONObject.toOpening(usedIds: MutableSet<String>): Opening? {
        val name = optString("name").trim()
        if (name.isEmpty()) return null
        val san = normalizedMoves(optString("moves"))
        if (san.isEmpty()) return null

        return runCatching {
            Opening(
                id = uniqueId(name, optString("eco"), usedIds),
                name = name,
                description = optString("description").trim(),
                side = side(optString("side")),
                line = san,
                eco = optString("eco").trim().ifBlank { null },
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

    private fun side(raw: String): PieceColor =
        if (raw.trim().equals("black", ignoreCase = true)) PieceColor.BLACK else PieceColor.WHITE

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