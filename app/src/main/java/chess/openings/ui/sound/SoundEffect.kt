package chess.openings.ui.sound

import chess.openings.R
import chess.openings.model.ChessPosition
import chess.openings.model.PieceType
import kotlin.math.abs

enum class SoundEffect(val resId: Int) {
    MOVE(R.raw.move),
    CAPTURE(R.raw.capture),
    CASTLE(R.raw.castle),
    RIGHT(R.raw.right),
    WRONG(R.raw.wrong),
    DONE(R.raw.done),
}

fun ChessPosition.soundFor(move: String): SoundEffect {
    val from = move.take(2)
    val to = move.drop(2).take(2)
    val piece = pieces[from]
    val fileDistance = abs(from[0] - to[0])
    return when {
        piece?.type == PieceType.KING && fileDistance == 2 -> SoundEffect.CASTLE
        pieces[to] != null -> SoundEffect.CAPTURE
        piece?.type == PieceType.PAWN && fileDistance == 1 -> SoundEffect.CAPTURE
        else -> SoundEffect.MOVE
    }
}